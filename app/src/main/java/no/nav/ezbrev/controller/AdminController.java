package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.objects.*;
import no.nav.ezbrev.domain.to.MaskReply;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.*;
import no.nav.ezbrev.security.internal.ApplicationRole;
import no.nav.ezbrev.security.internal.User;
import no.nav.ezbrev.util.ShellUtils;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.Path;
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

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private BrevpakkeRepository brevpakkeRepository;

    @Inject
    private MaskRepository maskRepository;

    @Inject
    private DokumentVariantRepository dokumentVariantRepository;

    @Inject
    private DokumentmalRepository dokumentmalRepository;

    @Inject
    private FilinfoRepository filinfoRepository;

    @Inject
    private BestillController bestillController;

    @Inject
    private ShellUtils shellUtils;


    @GetMapping(value = "/isAdmin")
    public Boolean isUserAdmin() {
        if (User.getUser().getRoles().contains(ApplicationRole.ROLE_ADMIN)) {
            return true;
        }
        return false;
    }

    @GetMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody List<Mask> findMasksForDokumentmal(@PathVariable("dokumenttypeId") String dokumenttypeId) throws EzbrevFunctionalException{
        Long dokumentmalId = getDokumentIdfromDokumenttypeId(dokumenttypeId);
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        EzbrevAssert.notNull(dokumentmal, "Finner ikke dokumentmal med dokumenttypeId = " + dokumenttypeId);
        List<Mask> maskList= new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmal));
        return maskList;
    }

    @GetMapping(value = "/brevdata/{brevdataId}/masks")
    public @ResponseBody Map<Integer, List<Mask>> findMasksForBrevdataAndGroupBySideNr(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException{
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        EzbrevAssert.notNull(dokumentmalId, "Finner ikke tilhørende dokumentmal til brevdata med brevdataId = " + brevdataId);
        List<Mask> maskList = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
        return maskList.stream().collect(groupingBy(Mask::getSidenr));
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody Mask saveMask(@RequestBody Mask mask, @PathVariable("dokumenttypeId") String dokumenttypeId)  throws EzbrevFunctionalException, EzbrevTechnicalException {
        EzbrevAssert.notNull(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
        EzbrevAssert.notNull(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
        EzbrevAssert.notNull(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
        EzbrevAssert.notNull(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
        EzbrevAssert.notNull(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

        mask.arrange();
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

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
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon", e);
        }

    }

////    @SecureAdmin
//    @ResponseStatus(HttpStatus.CREATED)
//    @PostMapping(value = "/brevdata/{brevdataId}/masks")
//    public void saveMasksForBrevdata(@RequestBody @Validated ArrayList<Mask> masks, @PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException, EzbrevTechnicalException {
//        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
//        EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
//        Long dokumentmalId = brevdata.getDokumentmal().getDokumentmalId();
//        EzbrevAssert.notNull(dokumentmalId, "Fant ingen dokumentmal tilhørende denne brevdataen");
//        String dokumenttypeId = dokumentmalRepository.findDokumenttypeIdbyDokumentmal(dokumentmalId);
////        maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)).clear();
//        for(Mask item : masks){
//            saveMask(item, dokumenttypeId);
//        }
//    }

    @ApiOperation(value = "Legge til maske", notes = "Dette kallet tar inn brevdataId og miljøet det er i, samt den nye masken. Deretter returneres den nye siden med maskeringen nå markert.")
//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevdata/{brevdataId}/masks/{env}")
    public MaskReply saveMaskForBrevdata(@RequestBody @Validated Mask mask, @PathVariable("brevdataId") Long brevdataId, @PathVariable("env") String env)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        EzbrevAssert.notNull(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
        EzbrevAssert.notNull(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
        EzbrevAssert.notNull(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
        EzbrevAssert.notNull(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
        EzbrevAssert.notNull(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

        mask.arrange();
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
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
//        maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)).clear();

        return MaskReply.builder().png(bestillController.maskedPage(brevdataId,mask.getSidenr(),env)).build();
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevpakke/leveranse/{brevpakkeId}/{leveransenavn}")
    public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId, @PathVariable("leveransenavn") String leveransenavn) throws EzbrevTechnicalException, EzbrevFunctionalException{
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        EzbrevAssert.notNull(brevpakke, "Fant ingen brevpakke med brevpakkeID = " + brevpakkeId);
        brevpakke.setLeveranse(leveransenavn);
        try{
            brevpakkeRepository.save(brevpakke);
        }
        catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon", e);
        }
    }

    @ApiOperation(value = "Slette brevdata", notes = "Dette kallet tar inn brevdataId og sletter den brevdataen.")
//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}")
    public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
        Dokumentvariant godkjent = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);

        if (godkjent != null){
            try{
                dokumentVariantRepository.delete(godkjent);
            } catch(Exception e){
                log.warn("Det oppstod en feil under forsøk på sletting i dokumentvariantdatabasen", e);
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

//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/mask/{maskId}")
    public void deleteMask(@PathVariable("maskId") Long maskId) throws EzbrevTechnicalException, EzbrevFunctionalException{
        EzbrevAssert.notNull(maskRepository.findMaskByMaskId(maskId), "Finner ikke maskering med maskeringsId = " + maskId);
        try {
            maskRepository.deleteMaskByMaskId(maskId);
        } catch(Exception e) {
            log.warn("Det oppstod en feil under forsøk på sletting av maskering i databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting av maskering i databasen. Se Kibana for mer informasjon", e);
        }
    }

    @ApiOperation(value = "Slette masker", notes = "Dette kallet tar inn brevdataId og miljøet det er i, og sletter alle maskeringer som tilhører brevdatas dokumentmal. Deretter sendes det nye dokumentet - nå uten maskering.")
//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}/masks/{env}")
    public List<byte[]> deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId, @PathVariable("env") String env) throws EzbrevFunctionalException, EzbrevTechnicalException{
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

    //Denne funksjonen finner den nyligste dokumentmalId-en basert på dokumenttypeId. Dette er nødvendig siden frontend kun har dokumenttypeId, noe som ikke er unik i Ezbrev databasen.
    // Helst vil en at frontend sender brevdataId eller annet unike id-er.
    private Long getDokumentIdfromDokumenttypeId(String dokumenttypeId){
        List<Long> dokumentmalIdList = dokumentmalRepository.findDokumentmalIdBydokumenttypeId(dokumenttypeId);
        if(dokumentmalIdList.size() == 1) {
            Long dokumentmalId = dokumentmalIdList.get(0);
            return dokumentmalId;
        }
        else{
            Long dokumentmalId = dokumentmalRepository.findOpprettetDatoBydokumenttypeId(dokumenttypeId);
            return dokumentmalId;
        }
    }
}
