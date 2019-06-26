package no.nav.ezbrev.service;

import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.slf4j.MDC;
import org.springframework.util.Assert;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Transactional
public class GodkjennService {

    private final BrevdataRepository brevdataRepository;
    private final DokumentVariantRepository dokumentVariantRepository;
    private final FilinfoRepository filinfoRepository;


    public GodkjennService(BrevdataRepository brevdataRepository, DokumentVariantRepository dokumentVariantRepository,
                           FilinfoRepository filinfoRepository) {
        this.brevdataRepository = brevdataRepository;
        this.dokumentVariantRepository = dokumentVariantRepository;
        this.filinfoRepository = filinfoRepository;
    }

    public void godkjennBrevdata(Godkjenn godkjenn) {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(godkjenn.getBrevdataId());
        Assert.notNull(brevdata, "Kan ikke finne brevdata");

        Dokumentvariant dokumentvariant = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
        dokumentvariant = createAndSaveDokumentvariant(godkjenn, brevdata, dokumentvariant);

        filinfoRepository.deleteAllByDokumentvariant(dokumentvariant);

        savePngs(godkjenn, dokumentvariant);
        savePdf(godkjenn, dokumentvariant);
    }

    private Dokumentvariant createAndSaveDokumentvariant(Godkjenn godkjenn, Brevdata brevdata, Dokumentvariant dokumentvariant) {
        if (dokumentvariant == null) {
            dokumentvariant = new Dokumentvariant();
            dokumentvariant.setDokumentmal(brevdata.getDokumentmal());
            dokumentvariant.setBrevdata(brevdata);
        }
        dokumentvariant.setGodkjentAv(MDC.get(Constants.USER_ID));
        dokumentvariant.setBeskrivelse(godkjenn.getBeskrivelse());
        dokumentvariant.setGodkjentDato(LocalDateTime.now());
        dokumentvariant.setGodkjentMiljoe(godkjenn.getEnv());
        dokumentVariantRepository.save(dokumentvariant);
        return dokumentvariant;
    }

    private void savePngs(Godkjenn godkjenn, Dokumentvariant dokumentvariant){
        List<byte[]> pages = godkjenn.getPngPages();
        for (int i = 0; i < pages.size(); i++) {
            byte[] bytes = pages.get(i);
            filinfoRepository.save(FilInfo.builder()
                    .dokumentvariant(dokumentvariant)
                    .fil(bytes)
                    .filtypeKode(FiltypeKode.PNG)
                    .filnavn("page_" + String.valueOf(i + 1))
                    .build());
        }
    }

    private void savePdf(Godkjenn godkjenn, Dokumentvariant dokumentvariant) {
        filinfoRepository.save(FilInfo.builder()
                .dokumentvariant(dokumentvariant)
                .fil(godkjenn.getPdf())
                .filtypeKode(FiltypeKode.PDF)
                .filnavn("page_" + String.valueOf("pdf"))
                .build());
    }
}