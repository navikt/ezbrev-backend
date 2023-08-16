package no.nav.ezbrev.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentConsumer;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.GodkjennResponse;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.service.GodkjennService;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class GodkjennController {


	private final HentDokumentConsumer hentDokumentConsumer;
	private final DokumentVariantRepository dokumentVariantRepository;
	private final BrevdataRepository brevdataRepository;
	private final FilinfoRepository filinfoRepository;
	private final PdfDokumentProdusertService pdfDokumentProdusertService;
	private final GodkjennService godkjennService;

	public GodkjennController(HentDokumentConsumer hentDokumentConsumer, DokumentVariantRepository dokumentVariantRepository, BrevdataRepository brevdataRepository, FilinfoRepository filinfoRepository, PdfDokumentProdusertService pdfDokumentProdusertService, GodkjennService godkjennService) {
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.dokumentVariantRepository = dokumentVariantRepository;
		this.brevdataRepository = brevdataRepository;
		this.filinfoRepository = filinfoRepository;
		this.pdfDokumentProdusertService = pdfDokumentProdusertService;
		this.godkjennService = godkjennService;
	}

	@Operation(summary = "Godkjenn", description = "Dette kallet tar inn et godkjenn-objekt og returnerer en respons med en melding om" +
			"resultatet av godkjenningen.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/brevdata/godkjenn")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "godkjenn"}, percentiles = {0.5, 0.95})
	public @ResponseBody
	GodkjennResponse godkjenn(@RequestBody Godkjenn godkjenn) throws EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "godkjenn");
		assertGodkjenHasNecessaryAttributes(godkjenn);
		Environment env = EzbrevAssert.getEnv(godkjenn.getEnv());
		BestillResponse response = hentDokumentConsumer.getDokument(godkjenn.getJournalpostId(),
				godkjenn.getDokumentInfoId(), env);
		try {
			log.info(String.format("%s har mottat kall til å godkjenne brevdata med journalpostId=%s, dokumentinfoId=%s og env=%s ", MDC
					.get(MDCConstants.MDC_REQUEST_ID), godkjenn.getJournalpostId(), godkjenn.getDokumentInfoId(), godkjenn.getEnv()));
			List<byte[]> pages = pdfDokumentProdusertService.konverterPdfToImage(response.getDocument());
			godkjenn.setPngPages(pages);
			godkjenn.setPdf(response.getDocument());
			godkjennService.godkjennBrevdata(godkjenn);
			log.info(String.format("%s har godkjent brevdata med journalpostId=%s, dokumentinfoId=%s og env=%s ", MDC
					.get(MDCConstants.MDC_REQUEST_ID), godkjenn.getJournalpostId(), godkjenn.getDokumentInfoId(), godkjenn.getEnv()));

		} catch (EzbrevFunctionalException e) {
			log.warn(String.format("%s Kann ikke godkjenn brevdata med feilmelding=%s", MDC
					.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s Kann ikke godkjenn brevdata med feilmelding=%s", MDC
					.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()), HttpStatus.BAD_REQUEST);
		}
		return GodkjennResponse.builder().message("Brevdata godkjent").build();

	}

	@Operation(summary = "Hent godkjent", description = "Dette kallet tar inn brevdataiden for å finne tilhørende godkjente pdf.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@GetMapping(value = "/brevdata/hentLastGodkjent/{brevdataId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "hentLastGodkjent"}, percentiles = {0.5, 0.95})
	public BestillResponse hentLastGodkjent(@PathVariable(value = "brevdataId") Long brevdataId) throws EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "hentLastGodkjent");
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Dokumentvariant dokumentvariant = brevdata.map(brev -> dokumentVariantRepository.findDokumentvariantByBrevdata(brev))
				.orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ingen dokumentvariant med brevdataId=%s", brevdataId)));
		List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);
		EzbrevAssert.notEmpty(filInfos, "Ingen godkjente filer funnet for dokumentvarianten.");

		List<byte[]> files = filInfos.stream()
				.filter(filInfo -> filInfo.getFiltypeKode() == FiltypeKode.PDF)
				.map(fil -> fil.getFil())
				.collect(Collectors.toList());
		log.info(String.format("%s har hentet godkjent pdf dokuemtnt med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		return BestillResponse.builder()
				.document(files.get(0))
				.build();
	}

	private void assertGodkjenHasNecessaryAttributes(@RequestBody Godkjenn godkjenn) {
		Assert.notNull(godkjenn.getBrevdataId(), "Kan ikke godkjenne brevdata. Mangler brevdataId");
		Assert.hasText(godkjenn.getEnv(), "Kan ikke godkjenne brevdata. Mangler miljø");
		Assert.hasText(godkjenn.getBeskrivelse(), "Kan ikke godkjenne brevdata. Mangler beskrivelse");
		Assert.hasText(godkjenn.getJournalpostId(), "Kan ikke godkjenne brevdata. Mangler journalpostId");
		Assert.hasText(godkjenn.getDokumentInfoId(), "Kan ikke godkjenne brevdata. Mangler dokumentInfoId");
	}
}
