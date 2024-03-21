package no.nav.ezbrev.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentConsumer;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.RegtestTo;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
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

import java.util.Optional;

import static java.lang.String.format;
import static no.nav.ezbrev.config.mdc.MDCConstants.MDC_REQUEST_ID;

@Slf4j
@RestController
@RequestMapping(value = "/rest", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class SammenlignController {

	private final HentDokumentConsumer hentDokumentConsumer;
	private final SammenlignService sammenlignService;
	private final BrevdataRepository brevdataRepository;
	private final DokprodConsumer dokprodConsumer;

	public SammenlignController(HentDokumentConsumer hentDokumentConsumer,
								SammenlignService sammenlignService,
								BrevdataRepository brevdataRepository,
								DokprodConsumer dokprodConsumer) {
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.sammenlignService = sammenlignService;
		this.brevdataRepository = brevdataRepository;
		this.dokprodConsumer = dokprodConsumer;
	}

	@Operation(summary = "Sammenlign", description = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
			"brevet som liger som godkjent i databasen.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/sammenlign")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "sammenlign"}, percentiles = {0.5, 0.95})
	public SammenlignReply sammenlign(@Valid @RequestBody Sammenlign sammenlign) throws Exception{
		MDC.put(MDC_REQUEST_ID, "sammenlign");
		log.info("EzBrev har mottatt kall om å sammenligne brev");

		Environment env = EzbrevAssert.getEnv(sammenlign.getEnv());
		BestillResponse response;

		if (sammenlign.getJournalpostId() == null || sammenlign.getDokumentInfoId() == null) {
			String xml = sammenlign.getXmlData() != null ? sammenlign.getXmlData() : brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId()).get().getXmlInnhold();
			EzbrevAssert.notNull(xml, "Finner ikke XML.");
			log.info("Fant brevdata! Bestiller fra dokprod");

			response = dokprodConsumer.bestill(env, Bestill.builder()
					.xml(xml)
					.brevmal(sammenlign.getBrevmal())
					.rediger(false)
					.build());
		} else {
			response = hentDokumentConsumer.getDokument(sammenlign.getJournalpostId(), sammenlign.getDokumentInfoId(), env);
		}

		log.info(format("%s har sammelignet to pdf med journalpostId=%s, brevdataId=%s og dokumentInfoId=%s ",
				MDC.get(MDC_REQUEST_ID), sammenlign.getJournalpostId(), sammenlign.getBrevdataId(), sammenlign.getDokumentInfoId()));

		return sammenlignService.pdfComparator(response.getDocument(), sammenlign);
	}

	@Operation(summary = "Sammenlignprosent", description = "Dette kallet tar inn en request som spesifiserer hvilket brev som skal sammenlignes med det " +
			"brevet som liger som godkjent i databasen og returnerer prosentvis likhet mellom de to brevene.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/sammenlignprosent/{env}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "sammenlignPercentage"}, percentiles = {0.5, 0.95})
	public RegtestTo sammenlignPercentage(@PathVariable("env") String env, @Valid @RequestBody Sammenlign sammenlign) throws Exception {
		MDC.put(MDC_REQUEST_ID, "sammenlignPercentage");
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(sammenlign.getBrevdataId());

		Environment miljo = EzbrevAssert.getEnv(sammenlign.getEnv());
		BestillResponse response;

		if (brevdata.isPresent()) {
			log.info(format("%s har mottatt kall for å sammenligne brevdokument med brevdataId=%s",
					MDC.get(MDC_REQUEST_ID), brevdata.get().getBrevdataId()));
			response = dokprodConsumer.bestill(miljo, Bestill.builder()
					.xml(brevdata.get().getXmlInnhold())
					.brevmal(sammenlign.getBrevmal())
					.rediger(false)
					.build());
		} else {
			throw new EzbrevFunctionalException(format("Fant ikke brevdata med brevdataId=%s", brevdata.get().getBrevdataId()));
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