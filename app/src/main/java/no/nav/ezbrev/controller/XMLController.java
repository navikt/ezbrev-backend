package no.nav.ezbrev.controller;


import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.to.Brevmals;
import no.nav.ezbrev.domain.to.LagreNyBrevdataFormat;
import no.nav.ezbrev.domain.to.UpdateBrevdataFormat;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.security.internal.User;
import org.slf4j.MDC;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = "*")
public class XMLController {

    @Inject
    private BrevdataRepository brevdataRepository;
    @Inject
    private DokumentmalRepository dokumentmalRepository;
    @Inject
    private BrevpakkeRepository brevpakkeRepository;

    @GetMapping(value ="/brevdatatest")
    public @ResponseBody Brevdata brevdatatest(){
        return brevdataRepository.findBrevdataByBrevdataId((long) 1);
    }

    @GetMapping(value ="/getbrevdatabyid/{brevdataID}")
    public @ResponseBody
    Brevdata getBrevdataByLogiskID(@PathVariable("brevdataID") Long brevdataID){
        return brevdataRepository.findBrevdataByBrevdataId(brevdataID);
    }

    @PostMapping(value = "/{brevpakke}/getBrevdatasByDokumentmalIds") public @ResponseBody ArrayList<Brevdata> getBrevdatasByDokumentmals(@PathVariable("brevpakke") String brevpakkeNavn, @RequestBody Brevmals brevmals) {
        List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
        List<Dokumentmal> dokumentmaler = new ArrayList<>();
        brevmals.getBrevmalIds().forEach(brevmal -> dokumentmaler.addAll(getDokumentmalsByBrevpakkelist(brevmal, brevpakker)));
        ArrayList<Brevdata> brevdata = new ArrayList<>();
        dokumentmaler.forEach(dokumentmal -> brevdata.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));
        brevdata.forEach(x -> {
            x.setXmlInnhold(null);
        });
        return brevdata;
    }

    @GetMapping(value ="/{brevpakke}/{mal}/brevdata")
    public @ResponseBody
    List<Brevdata> getAllLogiskeIDer(@PathVariable("mal") String mal, @PathVariable("brevpakke") String brevpakkeNavn) {
        List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
        List<Dokumentmal> dokumentmaler = getDokumentmalsByBrevpakkelist(mal, brevpakker);
        List<Brevdata> brevdata = new ArrayList<>();
        dokumentmaler.forEach(dokumentmal -> brevdata.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));
        brevdata.forEach(x -> {
            x.setDokumentmal(null);
            x.setXmlInnhold(null);
        });
        return brevdata;
    }

    private List<Dokumentmal> getDokumentmalsByBrevpakkelist(@PathVariable("mal") String mal, List<Brevpakke> brevpakker) {
        List<Dokumentmal> dokumentmaler = new ArrayList<>();
        brevpakker.stream().forEach(brevpakke -> {
            Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumenttypeIdAndBrevpakke(mal, brevpakke);
            if (dokumentmal != null) {
                dokumentmaler.add(dokumentmal);
            }
        });
        return dokumentmaler;
    }

    @PostMapping(value ="/postbrevdata")
    public @ResponseBody
    Brevdata postBrevdata(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat){
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

        assertLagreNyBrevdataFormatHasNecessaryAttributes(lagreNyBrevdataFormat);

        String navn = lagreNyBrevdataFormat.getBrevpakkenavn();
        Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByNavnAndLeveranseAndBrevpakkeVersjon(lagreNyBrevdataFormat.brevpakkenavn, "1", "1");
        if (brevpakke == null){
            brevpakke = createAndSaveNewBrevpakke(navn);
        }

        String dokumenttypeId = lagreNyBrevdataFormat.getDokumentmal();
        Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumenttypeIdAndBrevpakke(dokumenttypeId, brevpakke);
        if (dokumentmal == null){
            createAndSaveNewDokumentmal(lagreNyBrevdataFormat, brevpakke);
        }

        return createAndSaveNewBrevdata(lagreNyBrevdataFormat, dokumentmal);
    }

    @PostMapping(value ="/updatebrevdata")
    public @ResponseBody
    Brevdata updateBrevdata(@RequestBody UpdateBrevdataFormat updateBrevdataFormat) {
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

        Assert.notNull(updateBrevdataFormat.getBrevdataId(), "Kan ikke oppdatatere brevdata, må ha brevdataId");
        Assert.hasText(updateBrevdataFormat.getXml(), "Kan ikke oppdatatere brevdata, må ha Xml");

        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(updateBrevdataFormat.getBrevdataId());
        Assert.notNull(brevdata, "Finner ikke eksisterende brevdata med ID "+ updateBrevdataFormat.getBrevdataId());

        brevdata.setXmlInnhold(updateBrevdataFormat.getXml());
        return brevdataRepository.save(brevdata);
    }

    private Brevdata createAndSaveNewBrevdata(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat, Dokumentmal dokumentmal) {
        Brevdata brevdata = new Brevdata();
        brevdata.setBeskrivelse(lagreNyBrevdataFormat.getBeskrivelse());
        brevdata.setXmlInnhold(lagreNyBrevdataFormat.getXml());
        brevdata.setLogiskId("1");
        brevdata.setDokumentmal(dokumentmal);
        brevdataRepository.save(brevdata);
        return brevdata;
    }

    private void createAndSaveNewDokumentmal(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat, Brevpakke brevpakke) {
        Dokumentmal dokumentmal = new Dokumentmal();
        dokumentmal.setDokumenttypeId(lagreNyBrevdataFormat.getDokumentmal());
        dokumentmal.setTittel(lagreNyBrevdataFormat.getTittel());
        dokumentmal.setRedigerbar(lagreNyBrevdataFormat.isRedigerbar());
        dokumentmal.setBrevpakke(brevpakke);
        dokumentmal.setMalId("1");
        dokumentmalRepository.save(dokumentmal);
    }

    private Brevpakke createAndSaveNewBrevpakke(String navn) {
        Brevpakke brevpakke = new Brevpakke();
        brevpakke.setNavn(navn);
        brevpakke.setLeveranse("1");
        brevpakke.setBrevpakkeVersjon("1");
        brevpakke.setBrevpakkeSorterbarVersjon("1");
        brevpakkeRepository.save(brevpakke);
        return brevpakke;
    }

    private void assertLagreNyBrevdataFormatHasNecessaryAttributes(LagreNyBrevdataFormat lagreNyBrevdataFormat){
        Assert.notNull(lagreNyBrevdataFormat.getDokumentmal(), "Kan ikke lagre brevdata. Mangler dokumentmal");
        Assert.hasText(lagreNyBrevdataFormat.getBeskrivelse(), "Kan ikke lagre brevdata. Mangler beskrivelse");
        Assert.hasText(lagreNyBrevdataFormat.getXml(), "Kan ikke lagre brevdata. Mangler XML");
        Assert.hasText(lagreNyBrevdataFormat.getBrevpakkenavn(), "Kan ikke lagre brevdata. Mangler Brevpakkenavn");
        Assert.hasText(lagreNyBrevdataFormat.getTittel(), "Kan ikke lagre brevdata. Mangler Tittel");
    }

}
