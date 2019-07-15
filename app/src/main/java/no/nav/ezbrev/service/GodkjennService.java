package no.nav.ezbrev.service;


import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Transactional
@Component
@Slf4j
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



	public void godkjennBrevdata(Godkjenn godkjenn) throws EzbrevFunctionalException {
        Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(godkjenn.getBrevdataId());
        Dokumentvariant dokumentvariant= brevdata.map(brev ->
                createAndSaveDokumentvariant(godkjenn,brev,dokumentVariantRepository.findDokumentvariantByBrevdata(brev)))
                .orElseThrow(()->  new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%s",brevdata.get().getBrevdataId())));

        filinfoRepository.deleteAllByDokumentvariant(dokumentvariant);

        opprettPngs(godkjenn, dokumentvariant);
        log.info(String.format("%s har oppretet png-bilder fra ezbrev databasen. brevdataId=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID),godkjenn.getBrevdataId()));
        opprettPdf(godkjenn, dokumentvariant);
        log.info(String.format("%s har oppretet PDF dokument fra ezbrev databasen. brevdataId=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID),godkjenn.getBrevdataId()));
    }

    private Dokumentvariant createAndSaveDokumentvariant(Godkjenn godkjenn, Brevdata brevdata, Dokumentvariant dokumentvariant) {

       if(dokumentvariant.getDokumentvariantId()==null){
           dokumentvariant.setDokumentmal(brevdata.getDokumentmal());
           dokumentvariant.setBrevdata(brevdata);

       }

      dokumentvariant =  Dokumentvariant.builder()
                .godkjentAv(MDC.get(MDCConstants.USER_ID))
                .beskrivelse(godkjenn.getBeskrivelse())
                .godkjentDato(LocalDateTime.now())
                .godkjentMiljoe(godkjenn.getEnv())
                .build();

        dokumentVariantRepository.save(dokumentvariant);
        log.info(String.format("%s har opprettet og lagret dokumentvariant i ezbrev databasen. dokumentvarinatId=%s brevdataId=%s ",MDC
                .get(MDCConstants.MDC_REQUEST_ID),dokumentvariant.getDokumentvariantId(),brevdata.getBrevdataId()));
        return dokumentvariant;
    }

    private void opprettPngs(Godkjenn godkjenn, Dokumentvariant dokumentvariant){
        List<byte[]> pages = godkjenn.getPngPages();
        for (int i = 0; i < pages.size(); i++) {
            byte[] bytes = pages.get(i);

            filinfoRepository.save(FilInfo.builder()
                    .dokumentvariant(dokumentvariant)
                    .fil(bytes)
                    .filtypeKode(FiltypeKode.PNG)
                    .filnavn(String.format("page_%s",i + 1))
                    .build());
        }
    }

    private void opprettPdf(Godkjenn godkjenn, Dokumentvariant dokumentvariant) {
        filinfoRepository.save(FilInfo.builder()
                .dokumentvariant(dokumentvariant)
                .fil(godkjenn.getPdf())
                .filtypeKode(FiltypeKode.PDF)
                .filnavn("page_" +"pdf")
                .build());
    }
}