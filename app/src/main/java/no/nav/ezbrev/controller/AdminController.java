package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.MaskReply;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import no.nav.ezbrev.security.internal.ApplicationRole;
import no.nav.ezbrev.security.internal.SecureAdmin;
import no.nav.ezbrev.security.internal.User;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.transaction.Transactional;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;

@RestController
@RequestMapping("rest/admin")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
@Transactional
public class AdminController {

    private final BrevdataRepository brevdataRepository;
    private final BrevpakkeRepository brevpakkeRepository;
    private final MaskRepository maskRepository;
    private final DokumentVariantRepository dokumentVariantRepository;
    private final DokumentmalRepository dokumentmalRepository;
    private final FilinfoRepository filinfoRepository;
    private final BestillController bestillController;

    public AdminController(BrevdataRepository brevdataRepository, BrevpakkeRepository brevpakkeRepository, MaskRepository maskRepository,
                           DokumentVariantRepository dokumentVariantRepository, DokumentmalRepository dokumentmalRepository,
                           FilinfoRepository filinfoRepository, BestillController bestillController) {
        this.brevdataRepository = brevdataRepository;
        this.brevpakkeRepository = brevpakkeRepository;
        this.maskRepository = maskRepository;
        this.dokumentVariantRepository = dokumentVariantRepository;
        this.dokumentmalRepository = dokumentmalRepository;
        this.filinfoRepository = filinfoRepository;
        this.bestillController = bestillController;
    }

    @GetMapping(value = "/isAdmin")
    public Boolean isUserAdmin() {

        return User.getUser().getRoles().contains(ApplicationRole.ROLE_ADMIN.name());
    }

    @GetMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody List<Mask> findMasksForDokumentmal(@PathVariable("dokumenttypeId") String dokumenttypeId)
            throws EzbrevFunctionalException{
        MDC.put(MDCConstants.MDC_REQUEST_ID,"findMasksForDokumentmal");
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(getDokumentIdfromDokumenttypeId(dokumenttypeId));
        EzbrevAssert.notNull(dokumentmal, "Finner ikke dokumentmal med dokumenttypeId = " + dokumenttypeId);
        log.info(String.format("%s har mottat kall om å hente masks for dokumentmal med dokumenttypeId=%s",MDC.get(MDCConstants.CALL_ID),dokumenttypeId));
        return new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmal));
    }

    @GetMapping(value = "/brevdata/{brevdataId}/masks")
    public @ResponseBody Map<Integer, List<Mask>> findMasksForBrevdataAndGroupBySideNr(@PathVariable("brevdataId") Long brevdataId)
            throws EzbrevFunctionalException{
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        EzbrevAssert.notNull(dokumentmalId, "Finner ikke tilhørende dokumentmal til brevdata med brevdataId = " + brevdataId);
        List<Mask> maskList = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
        return maskList.stream().collect(groupingBy(Mask::getSidenr));
    }

    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody Mask saveMask(@RequestBody Mask mask,
                                       @PathVariable("dokumenttypeId") String dokumenttypeId)
            throws EzbrevFunctionalException, EzbrevTechnicalException {

        assertMaskBrevDataForAttributes(mask);
        mask.arrange();
        EzbrevAssert.notNull(dokumenttypeId, "DokumenttypeId kan ikke være null");
        Long dokumentmalId = getDokumentIdfromDokumenttypeId(dokumenttypeId);
        Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        EzbrevAssert.notNull(censorDokumentmal, "Finner ikke dokumentmal med dokumenttypeId = " + dokumenttypeId);
        mask.setDokumentmal(censorDokumentmal);

        try{
            return maskRepository.save(mask);
        }
        catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
            throw new EzbrevTechnicalException(String.format("%s oppstod en feil under forsøk på å lagre til database med dokumenttypeId=%s, dokumentmalId=%s og feilmelding=%s",
                    MDC.get(MDCConstants.CALL_ID),dokumenttypeId,dokumentmalId,e.getMessage()));
        }
    }

    @ApiOperation(value = "Legge til maske", notes = "Dette kallet tar inn brevdataId og miljøet det er i, samt den nye masken. Deretter returneres den nye siden med maskeringen nå markert.")
    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevdata/{brevdataId}/masks/{env}")
    public @ResponseBody MaskReply saveMaskForBrevdata(@RequestBody @Validated Mask mask,
                                         @PathVariable("brevdataId") Long brevdataId,
                                         @PathVariable("env") String env)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {

        assertMaskBrevDataForAttributes(mask);
        mask.arrange();

        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, String.format("Fant ingen brevdata med brevdataId =%s ",brevdataId));
        Long dokumentmalId = brevdata.getDokumentmal().getDokumentmalId();
        EzbrevAssert.notNull(dokumentmalId, "Fant ingen dokumentmal tilhørende denne brevdataen");

        Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        mask.setDokumentmal(censorDokumentmal);
        try {
            maskRepository.save(mask);
        } catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon", e);
        }
        return MaskReply.builder().png(bestillController.maskedPage(brevdataId,mask.getSidenr(),env)).build();
    }

    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevpakke/leveranse/{brevpakkeId}/")
    public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId)
            throws EzbrevTechnicalException, EzbrevFunctionalException{
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        EzbrevAssert.notNull(brevpakke, "Fant ingen brevpakke med brevpakkeID = " + brevpakkeId);
        try{
            brevpakkeRepository.save(brevpakke);
        }
        catch(Exception e){
            log.warn(String.format("%s oppstod en feil under forsøk på å lagre til databasen med brevpakkeId=%s og feilmelding=%s",MDC.get(MDCConstants.CALL_ID),brevpakkeId, e.getMessage()));
            throw new EzbrevTechnicalException(String.format("%s oppstod en feil under forsøk på å lagre til databasen med brevpakkeId=%s og feilmelding=%s",MDC.get(MDCConstants.CALL_ID),brevpakkeId, e.getMessage()), e);
        }
    }

    @ApiOperation(value = "Slette brevdata", notes = "Dette kallet tar inn brevdataId og sletter den brevdataen.")
    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}")
    public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
        Dokumentvariant godkjent = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);

        if (godkjent != null){
            try{
                dokumentVariantRepository.delete(godkjent);
            } catch(Exception e){
                log.warn(String.format("%s oppstod en feil under forsøk på sletting i dokumentvariantdatabasen med brevdataId=%s og feilmelding=%s",
                        MDC.get(MDCConstants.CALL_ID),brevdataId, e.getMessage()));
                throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i dokumentvariantdatabasen. Se Kibana for mer informasjon", e);
            }
            if (filinfoRepository.findAllByDokumentvariant(godkjent) != null){
                try{
                    filinfoRepository.deleteAllByDokumentvariant(godkjent);
                } catch (Exception e){
                    log.warn("Det oppstod en feil under forsøk på sletting under forsøk på filinfodatabasen", e);
                    throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i filinfodatabasen. Se Kibana for mer informasjon", e);
                }
            }
        }
        try{
            brevdataRepository.deleteBrevdataByBrevdataId(brevdataId);
        } catch (Exception e){
            log.warn("Det oppstod en feil i sletting under forsøk på brevdata-databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i brevdata-databasen. Se Kibana for mer informasjon", e);
        }
    }

    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/mask/{maskId}")
    public void deleteMask(@PathVariable("maskId") Long maskId)
            throws EzbrevTechnicalException, EzbrevFunctionalException{
        EzbrevAssert.notNull(maskRepository.findMaskByMaskId(maskId), String.format("Finner ikke maskering med maskeringsId =%s",maskId));
        try {
            maskRepository.deleteMaskByMaskId(maskId);
        } catch(Exception e) {
            log.warn(String.format(" %s oppstod en feil under forsøk på sletting av maskering i databasen med maskId=%s,  feilmelding=%s", MDC.get(MDCConstants.CALL_ID),maskId,e.getMessage()));
            throw new EzbrevTechnicalException(String.format(" %s oppstod en feil under forsøk på sletting av maskering i databasen med maskId=%s,  feilmelding=%s",
                    MDC.get(MDCConstants.CALL_ID),maskId,e.getMessage()));
        }
    }

    @ApiOperation(value = "Slette masker", notes = "Dette kallet tar inn brevdataId og miljøet det er i, og sletter alle maskeringer som tilhører brevdatas dokumentmal. Deretter sendes det nye dokumentet - nå uten maskering.")
    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}/masks/{env}")
    public @ResponseBody List<byte[]> deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId,
                                               @PathVariable("env") String env)
            throws EzbrevFunctionalException, EzbrevTechnicalException{
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
        Dokumentmal dokumentmal = brevdata.getDokumentmal();
        EzbrevAssert.notNull(dokumentmal, "Fant ingen dokumentmal tilhørende denne brevdataen");
        try{
            maskRepository.deleteMasksByDokumentmal(dokumentmal);
            return bestillController.pngPages(env, brevdataId);
        }catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på sletting av maskeringer i databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting av maskeringer i databasen. Se Kibana for mer informasjon", e);
        }
    }

    //Denne funksjonen finner den nyligste dokumentmalId-en basert på dokumenttypeId. Dette er nødvendig siden frontend kun har dokumenttypeId,
    //noe som ikke er unik i Ezbrev databasen. Helst vil en at frontend sender brevdataId eller annet unike id-er.
    private Long getDokumentIdfromDokumenttypeId(String dokumenttypeId){
        List<Long> dokumentmalIdList = dokumentmalRepository.findDokumentmalIdBydokumenttypeId(dokumenttypeId);


       return dokumentmalIdList.size()==1?dokumentmalIdList.get(0):dokumentmalRepository.findOpprettetDatoBydokumenttypeId(dokumenttypeId);

    }

    private void assertMaskBrevDataForAttributes(Mask mask) throws EzbrevFunctionalException{

        EzbrevAssert.notNull(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
        EzbrevAssert.notNull(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
        EzbrevAssert.notNull(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
        EzbrevAssert.notNull(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
        EzbrevAssert.notNull(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

    }

}
