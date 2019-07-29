package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.RegtestTo;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.pdf.service.SammenlignService;
import no.nav.ezbrev.repository.BrevdataRepository;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping(value = "/rest", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class SammenlignController {

    private final HentDokumentConsumer hentDokumentConsumer;
    private final SammenlignService sammenlignService;
    private final BrevdataRepository brevdataRepository;
    private final DokprodConsumer dokprodConsumer;

    public SammenlignController(HentDokumentConsumer hentDokumentConsumer, SammenlignService sammenlignService, BrevdataRepository brevdataRepository, DokprodConsumer dokprodConsumer) {
        this.hentDokumentConsumer = hentDokumentConsumer;
        this.sammenlignService = sammenlignService;
        this.brevdataRepository = brevdataRepository;
        this.dokprodConsumer = dokprodConsumer;
    }

    @ApiOperation(value = "Sammenlign", notes = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
            "brevet som liger som godkjent i databasen.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/sammenlign")
	@Monitor(value = "ezbrev_request",extraTags = {"process_code","sammenlign"},percentiles = {0.5,0.95})
    public SammenlignReply sammenlign(@Valid @RequestBody Sammenlign sammenlign) throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {

        String env = sammenlign.getEnv();
        EzbrevAssert.hasText(env, "Miljø ikke spesifisert.");
        BestillResponse response;
        log.info("pdfComparator");

        if(sammenlign.getJournalpostId() == null || sammenlign.getDokumentInfoId() == null){

            String xml = sammenlign.getXml()!=null? sammenlign.getXml():
					brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId()).get().getXmlInnhold();
            EzbrevAssert.notNull(xml, "Finner ikke XML.");
            response = dokprodConsumer.bestill(env, Bestill.builder()
                    .xml(xml)
                    .brevmal(sammenlign.getBrevmal())
                    .rediger(false)
                    .build());
        } else {

            response = hentDokumentConsumer.getDokument(sammenlign.getJournalpostId(),sammenlign.getDokumentInfoId(), env);
        }
        return sammenlignService.pdfComparator(response.getDocument(), sammenlign);
    }

    @ApiOperation(value = "Sammenlignprosent", notes = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
            "brevet som liger som godkjent i databasen og returnerer prosentvis likhet mellom de to brevene.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/sammenlignprosent/{env}")
	@Monitor(value = "ezbrev_request",extraTags = {"process_code","sammenlignPercentage"},percentiles = {0.5,0.95})
    public RegtestTo sammenlignPercentage(@PathVariable("env") String env, @Valid @RequestBody  Sammenlign sammenlign) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
        Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId());
        BestillResponse response = BestillResponse.builder().build();
        if(brevdata.isPresent()){
            log.info(String.format("%s har mottat a kall til å sammenlign brev dokument med brevdataId=%s",
                    MDC.get(MDCConstants.MDC_REQUEST_ID),brevdata.get().getBrevdataId()));
           response =dokprodConsumer.bestill(env, Bestill.builder()
                    .xml(brevdata.get().getXmlInnhold())
                    .brevmal(sammenlign.getBrevmal())
                    .rediger(false)
                    .build());

        } else {
            throw new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%",brevdata.get().getBrevdataId()));
        }

        sammenlign = Sammenlign.builder()
                .dokumentInfoId((response.getDokumentInfoId()))
                .journalpostId(response.getJournalpostId())
                .env(env)
                .build();

        SammenlignReply sp = sammenlignService.sammenlignPercentage(response.getDocument(), sammenlign);
        return RegtestTo.builder()
                .brevdataId(sammenlign.getBrevdataId())
                .brevmal(sammenlign.getBrevmal())
                .percentage(sp.getPercentage())
                .build();
    }
}