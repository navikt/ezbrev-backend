package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.repository.*;
import no.nav.ezbrev.security.internal.SecureAdmin;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import javax.transaction.Transactional;
import java.util.ArrayList;

@RestController
@RequestMapping("rest/admin")
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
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


    @SecureAdmin
    @DeleteMapping(value = "/brevdata/{brevdataId}")
    public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        Assert.notNull(brevdataRepository.findBrevdataByBrevdataId(brevdataId), "Finner ikke brevdata med denne ID");
        brevdataRepository.deleteBrevdataByBrevdataId(brevdataId);
    }

    @SecureAdmin
    @DeleteMapping(value = "/brevpakke/{brevpakkeId}")
    public void deleteBrevpakke(@PathVariable("brevpakkeId") Long brevpakkeId) {
        Assert.notNull(brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId), "Finner ikke brevpakke med denne ID");
        brevpakkeRepository.deleteBrevpakkeByBrevpakkeId(brevpakkeId);
    }

    @SecureAdmin
    @DeleteMapping(value = "/mask/{maskId}")
    public void deleteMask(@PathVariable("maskId") Long maskId) {
        Assert.notNull(maskRepository.findMaskByMaskId(maskId), "Finner ikke maskering med denne ID");
        maskRepository.deleteMaskByMaskId(maskId);
    }

    @SecureAdmin
    @DeleteMapping(value = "/brevdata/{brevdataId}/masks")
    public void deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId) {
        Assert.notNull(dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId), "Finner ikke brevdata med denne IDen");
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        Assert.notNull(maskRepository.findAllByDokumentmal(dokumentmal), "Denne brevdataen har ingen maskeringer");
        maskRepository.deleteMasksByDokumentmal(dokumentmal);
    }

    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/dokumentmal/{dokumentmalId}/masks")
    public Mask postMask(@RequestBody Mask mask, @PathVariable("dokumentmalId") Long dokumentmalId)  {
        Assert.notNull(mask.getXStart(), "Mangler x_start");
        Assert.notNull(mask.getXSlutt(), "Mangler x_slutt");
        Assert.notNull(mask.getYStart(), "Mangler y_start");
        Assert.notNull(mask.getYSlutt(), "Mangler y_slutt");
        Assert.notNull(mask.getSidenr(), "Mangler sidenummer");

        mask.arrange();
        MDC.put(Constants.USER_ID, "JMJ");

        Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
        Assert.notNull(censorDokumentmal, "Couldn't find dokumentmal");
        mask.setDokumentmal(censorDokumentmal);

        return maskRepository.save(mask);
    }

    @SecureAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/brevdata/{brevdataId}/masks")
    public void postMasksForBrevdata(@RequestBody @Validated ArrayList<Mask> masks, @PathVariable("brevdataId") Long brevdataId) {
        Assert.notNull(brevdataRepository.findBrevdataByBrevdataId(brevdataId), "Fant ingen brevdata med denne ID");
        Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
//        maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)).clear();
        masks.stream().forEach(item -> postMask(item, dokumentmalId));
    }

    @SecureAdmin
    @PostMapping(value = "/brevpakke/leveranse/{brevpakkeId}/{leveransenavn}")
    public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId, @PathVariable("leveransenavn") String leveransenavn) {
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
        Assert.notNull(brevpakke, "Fant ingen brevpakke med denne ID");
        brevpakke.setLeveranse(leveransenavn);
        brevpakkeRepository.save(brevpakke);
    }


}
