package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.*;
import no.nav.ezbrev.exception.EzbrevAssert;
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

    @ApiOperation(value = "Sammenlign", notes = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
            "brevet som liger som godkjent i databasen.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/sammenlign")
    public SammenlignReply sammenlign(@Valid @RequestBody Sammenlign sammenlign)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        String journalpostId, dokumentInfoId;
        String env = sammenlign.getEnv();
        EzbrevAssert.hasText(env, "Miljø ikke spesifisert.");
        BestillResponse response;
        BestillResponse godkjent;
        log.info("sammenlign");
        if(sammenlign.getJournalpostId() == null || sammenlign.getDokumentInfoId() == null){
            String xml;
            if(sammenlign.getXml() != null)
                xml = sammenlign.getXml();
            else
                xml = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId()).getXmlInnhold();
            EzbrevAssert.notNull(xml, "Finner ikke XML.");
            response = dokprodConsumer.bestill(env, Bestill.builder()
                    .xml(xml)
                    .brevmal(sammenlign.getBrevmal())
                    .rediger(false)
                    .build());
            godkjent = dokprodConsumer.bestill("q0", Bestill.builder()
                    .xml(xml)
                    .brevmal(sammenlign.getBrevmal())
                    .rediger(false)
                    .build());
        } else {
            journalpostId = sammenlign.getJournalpostId();
            dokumentInfoId = sammenlign.getDokumentInfoId();
            response = hentDokumentConsumer.getDokument(journalpostId, dokumentInfoId, env);
            Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId());
            godkjent = dokprodConsumer.bestill("q0", Bestill.builder()
                    .xml(brevdata.getXmlInnhold())
                    .brevmal(brevdata.getDokumentmal().getDokumenttypeId())
                    .rediger(false)
                    .build());
        }
        SammenlignReply sp = sammenlignService.sammenlign(response.getDocument(), godkjent.getDocument(), sammenlign);

        return sp;
    }

    @ApiOperation(value = "Sammenlignprosent", notes = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
            "brevet som liger som godkjent i databasen og returnerer prosentvis likhet mellom de to brevene.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/sammenlignprosent/{env}")
    public RegtestTo sammenlignPercentage(@PathVariable("env") String env,
                                          @Valid @RequestBody Sammenlign sammenlign)
            throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId());
        EzbrevAssert.notNull(sammenlign.getBrevmal(), "Brevmal må spesifiseres.");
        EzbrevAssert.notNull(brevdata, "Finner ikke brevdata");
        BestillResponse response = dokprodConsumer.bestill(env, Bestill.builder()
                .xml(brevdata.getXmlInnhold())
                .brevmal(sammenlign.getBrevmal())
                .rediger(false)
                .build());
        sammenlign.setDokumentInfoId(response.getDokumentInfoId());
        sammenlign.setJournalpostId(response.getJournalpostId());
        sammenlign.setEnv(env);

        byte[] referanseDok = dokprodConsumer.bestill("q0", Bestill.builder()
                .xml(brevdata.getXmlInnhold())
                .brevmal(brevdata.getDokumentmal().getDokumenttypeId())
                .rediger(false)
                .build()).getDocument();
        SammenlignReply sp = sammenlignService.sammenlignPercentage(response.getDocument(), referanseDok, sammenlign);
        return RegtestTo.builder()
                .brevdataId(sammenlign.getBrevdataId())
                .brevmal(sammenlign.getBrevmal())
                .percentage(sp.getPercentage())
                .build();
    }
}