package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.objects.*;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.repository.*;
import no.nav.ezbrev.security.internal.SecureAdmin;
import no.nav.ezbrev.security.internal.User;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;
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



    // Brevpakke

    @GetMapping(value = "/brevpakke")
    public @ResponseBody List<Brevpakke> listBrevpakker() {
        return brevpakkeRepository.findAll();
    }

    @GetMapping(value = "/brevpakke/{navn}/{leveranse}")
    public @ResponseBody List<Brevpakke> listBrevpakkerMedNavnForLeveranse(@PathVariable("navn") String navn,
                                                             @PathVariable("leveranse") String leveranse) {
        List<Brevpakke> brevpakkeList = brevpakkeRepository.findAllByNavnAndLeveranse(navn, leveranse);
        Assert.notEmpty(brevpakkeList, "Finner ingen brevpakker med det navnet og leveransen");
        return brevpakkeList;
    }

    @GetMapping(value = "/brevpakke/{brevpakkeId}")
    public @ResponseBody Brevpakke findBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) {
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        Assert.notNull(brevpakke, "fant ikke brevpakkeId=" + brevpakkeId);
        return brevpakke;
    }

    @GetMapping(value = "/brevpakke/{brevpakkeId}/dokumentmals")
    public @ResponseBody List<Dokumentmal> findDokumentmalsForBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) {
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        return dokumentmalRepository.findAllByBrevpakke(brevpakke);
    }

//     Dokumentmal

    @GetMapping(value = "/dokumentmal/{dokumentmalId}")
    public @ResponseBody Dokumentmal findDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) {
        return dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
    }

    @GetMapping(value = "/dokumentmal/{dokumentmalId}/dokumentvariants")
    public @ResponseBody List<Dokumentvariant> findDokumentvariantsForDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) {
        return dokumentVariantRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId));
    }

    @GetMapping(value = "/dokumentmal/{dokumentmalId}/brevdatas")
    public @ResponseBody List<Brevdata> findBrevdatasForDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) {
        return brevdataRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId));
    }

    @GetMapping(value = "/dokumentmal/{dokumentmalId}/masks")
    public @ResponseBody List<Mask> findMasksForDokumentmal(@PathVariable("dokumentmalId") Long dokumentmalId) {
        List<Mask> maskList= new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
        return maskList;
    }

    @GetMapping(value = "/brevdata/{brevdataId}/masks")
    public @ResponseBody Map<Integer, List<Mask>> findMasksForBrevdataAndGroupBySideNr(@PathVariable("brevdataId") Long brevdataId) {
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        List<Mask> maskList = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
        Assert.notEmpty(maskList, "Brevdatas dokumentmal har ingen maskeringer");
        return maskList.stream().collect(groupingBy(Mask::getSidenr));
    }

    // Brevdata

    @GetMapping(value = "/brevdata/{brevdataId}")
    public @ResponseBody Brevdata findBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        return brevdataRepository.findBrevdataByBrevdataId(brevdataId);
    }

    @GetMapping(value = "/brevdata/{brevdataId}/dokumentvariant")
    public @ResponseBody Dokumentvariant findDokumentvariantsForBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        return dokumentVariantRepository.findDokumentvariantByBrevdata(brevdataRepository.findBrevdataByBrevdataId(brevdataId));
    }

    // Dokumentvariant

    @GetMapping(value = "/dokumentvariant/{dokumentvariantId}")
    public @ResponseBody Dokumentvariant findDokumentvariant(@PathVariable("dokumentvariantId") Long dokumentvariantId) {
        return dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariantId);
    }

    @GetMapping(value = "/dokumentvariant/{dokumentvariantId}/filInfos")
    public @ResponseBody List<FilInfo> findFilInfosForDokumentvariant(@PathVariable("dokumentvariantId") Long dokumentvariantId) {
        return filinfoRepository.findAllByDokumentvariant(dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariantId));
    }

//    // FilInfo

    @GetMapping(value = "/filInfo/{filInfoId}")
    public @ResponseBody FilInfo findFilInfo(@PathVariable("filInfoId") Long filInfoId) throws Exception{
        Assert.notNull(filinfoRepository.findByFilInfoId(filInfoId), "Finner ikke filinfo med den IDen");
        return filinfoRepository.findByFilInfoId(filInfoId);
    }

//    // POST

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/dokumentmal/{dokumentmalId}/masks")
    public @ResponseBody Mask postMask(@RequestBody Mask mask, @PathVariable("dokumentmalId") Long dokumentmalId)  {
        Assert.notNull(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
        Assert.notNull(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
        Assert.notNull(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
        Assert.notNull(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
        Assert.notNull(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

        mask.arrange();
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + "-" + User.getUser().getDisplayName());

        Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        Assert.notNull(censorDokumentmal, "Couldn't find dokumentmal");
        mask.setDokumentmal(censorDokumentmal);

        return maskRepository.save(mask);
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevdata/{brevdataId}/masks")
    public void postMasksForBrevdata(@RequestBody @Validated ArrayList<Mask> masks, @PathVariable("brevdataId") Long brevdataId) throws EzbrevFunctionalException {
        EzbrevAssert.notNullFunc(brevdataRepository.findBrevdataByBrevdataId(brevdataId), "Fant ingen brevdata med denne ID");
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
//        maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)).clear();
        masks.stream().forEach(item -> postMask(item, dokumentmalId));
    }

//    @SecureAdmin
//    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevpakke/leveranse/{brevpakkeId}/{leveransenavn}")
    public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId, @PathVariable("leveransenavn") String leveransenavn) {
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        Assert.notNull(brevpakke, "Fant ingen brevpakke med denne ID");
        brevpakke.setLeveranse(leveransenavn);
        brevpakkeRepository.save(brevpakke);
    }

    // PUT

//    @PutMapping(value = "/brevdata/{brevdataId}")
//    public Brevdata putBrevdata(@RequestBody Brevdata brevdata, @PathVariable("brevdataId") Long brevdataId) {
//        Assert.isTrue(Objects.equals(brevdata.getBrevdataId(), brevdataId));
//        Brevdata brevdataRepo = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
////        if (brevdataRepo.isGodkjent()) {
////            User.assertAdmin(); FIX ETTER LDAP ER COMPLETE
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
    public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        Assert.notNull(brevdataRepository.findBrevdataByBrevdataId(brevdataId), "Finner ikke brevdata med denne ID");
        Dokumentvariant godkjent = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdataRepository.findBrevdataByBrevdataId(brevdataId));
        if (godkjent != null){
            dokumentVariantRepository.delete(godkjent);
        }
        if (filinfoRepository.findAllByDokumentvariant(godkjent) != null){
            filinfoRepository.deleteAllByDokumentvariant(godkjent);
        }
        brevdataRepository.deleteBrevdataByBrevdataId(brevdataId);
    }

//    @SecureAdmin
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping(value = "/brevpakke/{brevpakkeId}")
    public void deleteBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) {
        Assert.notNull(brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId), "Finner ikke brevpakke med denne ID");
        brevpakkeRepository.deleteBrevpakkeByBrevpakkeId(brevpakkeId);
    }

//    @SecureAdmin
@ResponseStatus(HttpStatus.OK)

@DeleteMapping(value = "/mask/{maskId}")
    public void deleteMask(@PathVariable("maskId") Long maskId) {
        Assert.notNull(maskRepository.findMaskByMaskId(maskId), "Finner ikke maskering med denne ID");
        maskRepository.deleteMaskByMaskId(maskId);
    }

//    @SecureAdmin
@ResponseStatus(HttpStatus.OK)

@DeleteMapping(value = "/brevdata/{brevdataId}/masks")
    public void deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        Assert.notNull(dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId), "Finner ikke brevdata med denne IDen");
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        Assert.notNull(maskRepository.findAllByDokumentmal(dokumentmal), "Denne brevdataen har ingen maskeringer");
        maskRepository.deleteMasksByDokumentmal(dokumentmal);
    }



}
