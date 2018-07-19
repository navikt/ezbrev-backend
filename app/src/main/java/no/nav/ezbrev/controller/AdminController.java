package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.objects.*;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.*;
import no.nav.ezbrev.security.internal.ApplicationRole;
import no.nav.ezbrev.security.internal.User;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import javax.transaction.Transactional;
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


    @GetMapping(value = "/isAdmin")
    public Boolean isUserAdmin() {
        if (User.getUser().getRoles().contains(ApplicationRole.ROLE_ADMIN)) {
            return true;
        }
        return false;
    }

    // Brevpakke

//    @GetMapping(value = "/brevpakke")
//    public @ResponseBody List<Brevpakke> listBrevpakker() throws EzbrevFunctionalException{
//        List<Brevpakke> brevpakkeList = brevpakkeRepository.findAll();
//        EzbrevAssert.notEmptyFunc(brevpakkeList, "Ingen brevpakker funnet");
//        return brevpakkeRepository.findAll();
//    }
//
//    @GetMapping(value = "/brevpakke/{navn}/{leveranse}")
//    public @ResponseBody List<Brevpakke> listBrevpakkerMedNavnForLeveranse(@PathVariable("navn") String navn,
//                                                             @PathVariable("leveranse") String leveranse) throws EzbrevFunctionalException{
//        List<Brevpakke> brevpakkeList = brevpakkeRepository.findAllByNavnAndLeveranse(navn, leveranse);
//        EzbrevAssert.notEmptyFunc(brevpakkeList, "Finner ingen brevpakker med det navn = " + navn + " og leveranse = " + leveranse);
//        return brevpakkeList;
//    }
//
//    @GetMapping(value = "/brevpakke/{brevpakkeId}")
//    public @ResponseBody Brevpakke findBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) throws EzbrevFunctionalException{
//        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
//        EzbrevAssert.notNullFunc(brevpakke, "Fant ikke brevpakke med brevpakkeId = " + brevpakkeId);
//        return brevpakke;
//    }
//
//    @GetMapping(value = "/brevpakke/{brevpakkeId}/dokumentmals")
//    public @ResponseBody List<Dokumentmal> findDokumentmalsForBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) throws EzbrevFunctionalException{
//        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
//        EzbrevAssert.notNullFunc(brevpakke, "Finner ikke brevpakke med brevpakkeId = " + brevpakkeId);
//        return dokumentmalRepository.findAllByBrevpakke(brevpakke);
//    }


//     Dokumentmal

//    @GetMapping(value = "/dokumentmal/{dokumentmalId}")
//    public @ResponseBody Dokumentmal findDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) throws EzbrevFunctionalException{
//        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
//        EzbrevAssert.notNullFunc(dokumentmal, "Finner ikke dokumentmal med dokumentId = " + dokumentmalId);
//        return dokumentmal;
//    }
//
//    @GetMapping(value = "/dokumentmal/{dokumentmalId}/dokumentvariants")
//    public @ResponseBody List<Dokumentvariant> findDokumentvariantsForDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) throws EzbrevFunctionalException{
//        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
//        EzbrevAssert.notNullFunc(dokumentmal, "Finner ikke dokumentmal med dokumentId = " + dokumentmalId);
//        return dokumentVariantRepository.findAllByDokumentmal(dokumentmal);
//    }
//
//    @GetMapping(value = "/dokumentmal/{dokumentmalId}/brevdatas")
//    public @ResponseBody List<Brevdata> findBrevdatasForDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) throws EzbrevFunctionalException {
//        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
//        EzbrevAssert.notNullFunc(dokumentmal, "Finner ikke dokumentmal med dokumentId = " + dokumentmalId);
//        return brevdataRepository.findAllByDokumentmal(dokumentmal);
//    }

    @GetMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody List<Mask> findMasksForDokumentmal(@PathVariable("dokumenttypeId") String dokumenttypeId) throws EzbrevFunctionalException{
        Long dokumentmalId = getDokumentIdfromDokumenttypeId(dokumenttypeId);
        System.out.println(dokumentmalId);
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        EzbrevAssert.notNullFunc(dokumentmal, "Finner ikke dokumentmal med dokumenttypeId = " + dokumenttypeId);
        List<Mask> maskList= new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmal));
        return maskList;
    }

    @GetMapping(value = "/brevdata/{brevdataId}/masks")
    public @ResponseBody Map<Integer, List<Mask>> findMasksForBrevdataAndGroupBySideNr(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException{
//        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        Long dokumentmalId = brevdataRepository.findDokumentmalIdByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(dokumentmalId, "Finner ikke tilhørende dokumentmal til brevdata med brevdataId = " + brevdataId);
        List<Mask> maskList = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
        return maskList.stream().collect(groupingBy(Mask::getSidenr));
    }


    // Dokumentvariant

    @GetMapping(value = "/dokumentvariant/{dokumentvariantId}")
    public @ResponseBody Dokumentvariant findDokumentvariant(@PathVariable("dokumentvariantId") Long dokumentvariantId) throws EzbrevFunctionalException{
        Dokumentvariant dokumentvariant = dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariantId);
        EzbrevAssert.notNullFunc(dokumentvariant, "Finner ikke dokumentvariant med dokumentvariantId = " + dokumentvariantId);
        return dokumentvariant;
    }
    @GetMapping(value = "/brevdata/{brevdataId}/dokumentvariant")
    public @ResponseBody Dokumentvariant findDokumentvariantsForBrevdata(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException{
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Finner ikke brevdata med brevdataId = " + brevdataId);
        return dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
    }
    @GetMapping(value = "/dokumentvariant/{dokumentvariantId}/filInfos")
    public @ResponseBody List<FilInfo> findFilInfosForDokumentvariant(@PathVariable("dokumentvariantId") Long dokumentvariantId) throws EzbrevFunctionalException{
        Dokumentvariant dokumentvariant = dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariantId);
        EzbrevAssert.notNullFunc(dokumentvariant, "Finner ikke dokumentvariant med dokumentvariantId = " + dokumentvariantId);
        return filinfoRepository.findAllByDokumentvariant(dokumentvariant);
    }

//    // FilInfo

    @GetMapping(value = "/filInfo/{filInfoId}")
    public @ResponseBody FilInfo findFilInfo(@PathVariable("filInfoId") Long filInfoId) throws Exception{
        EzbrevAssert.notNullFunc(filinfoRepository.findByFilInfoId(filInfoId), "Finner ikke filinfo med filinfoId = " + filInfoId);
        return filinfoRepository.findByFilInfoId(filInfoId);
    }

//    // POST

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
    public @ResponseBody Mask postMask(@RequestBody Mask mask, @PathVariable("dokumenttypeId") String dokumenttypeId)  throws EzbrevFunctionalException, EzbrevTechnicalException {
        EzbrevAssert.notNullFunc(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
        EzbrevAssert.notNullFunc(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
        EzbrevAssert.notNullFunc(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
        EzbrevAssert.notNullFunc(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
        EzbrevAssert.notNullFunc(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

        mask.arrange();
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

        EzbrevAssert.notNullFunc(dokumenttypeId, "DokumenttypeId kan ikke være null");
        Long dokumentmalId = getDokumentIdfromDokumenttypeId(dokumenttypeId);
        Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        EzbrevAssert.notNullFunc(censorDokumentmal, "Finner ikke dokumentmal med dokumenttypeId = " + dokumenttypeId);
        mask.setDokumentmal(censorDokumentmal);

        try{
            return maskRepository.save(mask);
        }
        catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon", e);
        }

    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevdata/{brevdataId}/masks")
    public void postMasksForBrevdata(@RequestBody @Validated ArrayList<Mask> masks, @PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
        Long dokumentmalId = brevdata.getDokumentmal().getDokumentmalId();
        EzbrevAssert.notNullFunc(dokumentmalId, "Fant ingen dokumentmal tilhørende denne brevdataen");
        String dokumenttypeId = dokumentmalRepository.findDokumenttypeIdbyDokumentmal(dokumentmalId);
//        maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)).clear();
        for(Mask item : masks){
            postMask(item, dokumenttypeId);
        }
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevpakke/leveranse/{brevpakkeId}/{leveransenavn}")
    public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId, @PathVariable("leveransenavn") String leveransenavn) throws EzbrevTechnicalException, EzbrevFunctionalException{
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        EzbrevAssert.notNullFunc(brevpakke, "Fant ingen brevpakke med brevpakkeID = " + brevpakkeId);
        brevpakke.setLeveranse(leveransenavn);
        try{
            brevpakkeRepository.save(brevpakke);
        }
        catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon", e);
        }
    }

    // PUT
// NOTE : TRENGER VI FUNKSJONEN
//    @PutMapping(value = "/brevdata/{brevdataId}")
//    public Brevdata putBrevdata(@RequestBody Brevdata brevdata, @PathVariable("brevdataId") Long brevdataId) {
//        Assert.isTrue(Objects.equals(brevdata.getBrevdataId(), brevdataId));
//        Brevdata brevdataRepo = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
////        if (brevdataRepo.isGodkjent()) {
////            User.assertAdmin();
////        }
//        // Can't simply update, the references are ignored in json
//        brevdataRepo.setBeskrivelse(brevdata.getBeskrivelse());
//        brevdataRepo.setXmlInnhold(brevdata.getXmlInnhold());
//        // clear any godkjenning
//        brevdataRepo.setDokumentvariant(null);
//        return brevdataRepository.save(brevdataRepo);
//    }

    // DELETE

//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}")
    public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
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

//    @SecureAdmin // NOTE : Brukes ikke
//    @DeleteMapping(value = "/brevpakke/{brevpakkeId}")
//    public void deleteBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) {
//        Assert.notNull(brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId), "Finner ikke brevpakke med denne ID");
//        brevpakkeRepository.deleteBrevpakkeByBrevpakkeId(brevpakkeId);
//    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/mask/{maskId}")
    public void deleteMask(@PathVariable("maskId") Long maskId) throws EzbrevTechnicalException, EzbrevFunctionalException{
        EzbrevAssert.notNullFunc(maskRepository.findMaskByMaskId(maskId), "Finner ikke maskering med maskeringsId = " + maskId);
        try {
            maskRepository.deleteMaskByMaskId(maskId);
        } catch(Exception e) {
            log.warn("Det oppstod en feil under forsøk på sletting av maskering i databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting av maskering i databasen. Se Kibana for mer informasjon", e);
        }
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevdata/{brevdataId}/masks")
    public void deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException, EzbrevTechnicalException{
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
        Dokumentmal dokumentmal = brevdata.getDokumentmal();
        EzbrevAssert.notNullFunc(dokumentmal, "Fant ingen dokumentmal tilhørende denne brevdataen");
        try{
            maskRepository.deleteMasksByDokumentmal(dokumentmal);
        }catch(Exception e){
            log.warn("Det oppstod en feil under forsøk på sletting av maskeringer i databasen", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting av maskeringer i databasen. Se Kibana for mer informasjon", e);
        }
    }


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
