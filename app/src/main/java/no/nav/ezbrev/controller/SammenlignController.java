package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.*;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.SammenlignService;
import no.nav.ezbrev.repository.BrevdataRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import javax.validation.Valid;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping(value = "/rest", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class SammenlignController {

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Inject
    private SammenlignService sammenlignService;

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private DokprodConsumer dokprodConsumer;

    @Inject
    private BestillController bestillController;


    @PostMapping(value = "/sammenlign")
    public SammenlignReply sammenlign(@Valid @RequestBody Sammenlign sammenlign)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        String journalpostId, dokumentInfoId;
        String env = sammenlign.getEnv();
        BestillResponse response;
        if(sammenlign.getJournalpostId() == null || sammenlign.getDokumentInfoId() == null){
            response = bestillController.bestill(sammenlign.getEnv(), Bestill.builder()
            .brevmal(sammenlign.getBrevmal())
            .xml(sammenlign.getXml())
            .build());
        } else {
            journalpostId = sammenlign.getJournalpostId();
            dokumentInfoId = sammenlign.getDokumentInfoId();
            response = hentDokumentConsumer.getDokument(journalpostId, dokumentInfoId, env);
        }
        SammenlignReply sp = sammenlignService.sammenlign(response.getDocument(), sammenlign);

        return sp;
    }

    @PostMapping(value = "/sammenligntest")
    public SammenlignReply sammenlignTest( @Valid @RequestBody Sammenlign sammenlign)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        String journalpostId, dokumentInfoId;
        String env = sammenlign.getEnv();
        BestillResponse response;
        if(sammenlign.getJournalpostId() == null || sammenlign.getDokumentInfoId() == null){
            response = bestillController.bestill(sammenlign.getEnv(), Bestill.builder()
                    .brevmal(sammenlign.getBrevmal())
                    .xml(brevdataRepository.findById(sammenlign.getBrevdataId()).get().getXmlInnhold())
                    .build());
        } else {
            journalpostId = sammenlign.getJournalpostId();
            dokumentInfoId = sammenlign.getDokumentInfoId();
            response = hentDokumentConsumer.getDokument(journalpostId, dokumentInfoId, env);
        }
        SammenlignReply sp = sammenlignService.sammenlign(response.getDocument(), sammenlign);

        return sp;
    }

    @PostMapping(value = "/sammenlignprosent/{env}")
    public RegtestTo sammenlignPercentage(@PathVariable("env") String env,
                                               @Valid @RequestBody Sammenlign sammenlign) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
        long startTime = System.nanoTime();
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId());
        BestillResponse response = dokprodConsumer.bestill(env, Bestill.builder()
                .xml(brevdata.getXmlInnhold())
                .brevmal(sammenlign.getBrevmal())
                .rediger(false)
                .build());
        sammenlign.setDokumentInfoId(response.getDokumentInfoId());
        sammenlign.setJournalpostId(response.getJournalpostId());
        sammenlign.setEnv(env);
        SammenlignReply sp = sammenlignService.sammenlignPercentage(response.getDocument(), sammenlign);
        long endTime = System.nanoTime();
        log.info(String.format("Time: %s", (endTime-startTime)/1000));
        return RegtestTo.builder()
                .brevdataId(sammenlign.getBrevdataId())
                .brevmal(sammenlign.getBrevmal())
                .percentage(sp.getPercentage())
                .build();
    }
}