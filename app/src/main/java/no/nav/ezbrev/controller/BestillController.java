package no.nav.ezbrev.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.pdf.service.MaskColor;
import no.nav.ezbrev.pdf.service.MaskPageService;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class BestillController {

	private final HentDokumentConsumer hentDokumentConsumer;
	private final BrevdataRepository brevdataRepository;
	private final DokprodConsumer dokprodConsumer;
	private final MaskPageService maskPageService;
	private final MaskRepository maskRepository;
	private final PdfDokumentProdusertService pdfDokumentService;

	public BestillController(HentDokumentConsumer hentDokumentConsumer, BrevdataRepository brevdataRepository,
							 DokprodConsumer dokprodConsumer, MaskPageService maskPageService, MaskRepository maskRepository,
							 PdfDokumentProdusertService pdfDokumentService) {
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.brevdataRepository = brevdataRepository;
		this.dokprodConsumer = dokprodConsumer;
		this.maskPageService = maskPageService;
		this.maskRepository = maskRepository;
		this.pdfDokumentService = pdfDokumentService;

	}


	@GetMapping(value = "/brev/{env}/{journalpostId}/{dokumentId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "hentBrukerIdent"}, percentiles = {0.5, 0.95})
	public BestillResponse hentBrev(@PathVariable("env") String env,
									@PathVariable("journalpostId") String journalpostId,
									@PathVariable("dokumentId") String dokumentId) throws EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "hentBrev");
		log.info(String.format("%s har mottat kall til å hente brev for dokument med journalpostId=%s, dokumentId=%s og env=%s",
				MDC.get(MDCConstants.CONSUMER_ID), journalpostId, dokumentId, env));
		Environment miljo = EzbrevAssert.getEnv(env);
		BestillResponse bestillResponse = hentDokumentConsumer.getDokument(journalpostId, dokumentId, miljo);
		log.info(String.format("%s har hentet brev med env=%s,journalpostId=%s og dokumentId=%s ",
				MDC.get(MDCConstants.MDC_REQUEST_ID), env, journalpostId, dokumentId));
		return bestillResponse;
	}

	@Operation(summary = "Bestill", description = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevet som blir produsert blir deretter returnert.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/bestill/{env}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "bestill"}, percentiles = {0.5, 0.95})
	public @ResponseBody
	BestillResponse bestill(@PathVariable("env") String env, @RequestBody Bestill bestill) throws Exception {

		MDC.put(MDCConstants.MDC_REQUEST_ID, "bestill");
		EzbrevAssert.hasText(bestill.getBrevmal(), "mangler brevmal");
		EzbrevAssert.hasText(bestill.getXml(), "mangler xml");
		Environment miljo = EzbrevAssert.getEnv(env);
		try {
			log.info(String.format("%s har mottat kall til å bestille dokument på env=%s med journalpostId=%s, brevmal=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal()));
			BestillResponse bestillResponse = dokprodConsumer.bestill(miljo, bestill);
			log.info(String.format("%s har bestilt dokument fra dokprod i env=%s med journalpostId=%s og brevmal=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal()));
			return bestillResponse;
		} catch (EzbrevFunctionalException | IOException e) {
			log.warn(String.format("%s kan ikke bestille dokument fra dokprod i env=%s med journalpostId=%s ,brevmal=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal(), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s kan ikke bestill dokument fra dokprod i env=%s med journalpostId=%s og brevmal=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal(), e.getMessage()));

		} catch (EzbrevTechnicalException e) {
			log.warn(String.format("%s kan ikke bestill dokument fra dokprod i env=%s med journalpostId=%s og brevmal=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal(), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s kan ikke bestill dokument fra dokprod i env=%s med journalpostId=%s og brevmal=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, bestill.getJournalpostId(), bestill.getBrevmal(), e.getMessage()), e.getHttpStatus());

		}

	}


	@Operation(summary = "Bestill", description = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevdata med gitt id hentes fra databasen. Kun journalpostId og dokumentInfoId returneres.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/bestillutendokument/{env}/{brevdataId}")
	public @ResponseBody
	JournalPostDokumentInfo bestillUtenDokument(@PathVariable("env") String env,
												@PathVariable("brevdataId") Long brevdataId,
												@RequestBody Bestill bestill) throws Exception{
		Environment miljo = EzbrevAssert.getEnv(env);
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		MDC.put(MDCConstants.MDC_REQUEST_ID, "bestillUtenDokument");
		log.info(String.format("%s har mottat kall til å bestille brevdata uten dokument med brevdataId=%s", MDC
				.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		if (brevdata.isPresent()) {
			bestill.setXml(brevdata.get().getXmlInnhold());
		}

		log.info(String.format("%s har produsert brev med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		return dokprodConsumer.produserBrev(bestill, miljo);
	}

	@Operation(summary = "Bestill", description = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevdata med gitt id hentes fra databasen. Brevet som blir produsert blir deretter returnert.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@PostMapping(value = "/bestill/{env}/{brevdataId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "bestillBrevdata"}, percentiles = {0.5, 0.95})
	public BestillResponse bestillBrevdata(@PathVariable("env") String env,
										   @PathVariable("brevdataId") Long brevdataId,
										   @RequestBody Bestill bestill) throws Exception {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);

		if (brevdata.isPresent()) {
			log.info(String.format("%s har mottat kall om å bestille av brev med env=%s og brevddataId=%s", MDC.get(MDCConstants.CONSUMER_ID), env, brevdataId));
			bestill.setXml(brevdata.get().getXmlInnhold());
			return bestill(env, bestill);

		} else {
			log.warn(String.format("Feilet: Mangler brevmal og brevdata med journalpostId=%s og brevdataId=%s", bestill.getJournalpostId(), brevdataId));
			throw new EzbrevFunctionalException(String.format("Mangler brevmal og brevdata med  journalpostId=%s og brevdataId=%s.", bestill.getJournalpostId(), brevdataId));
		}

	}

	@Operation(summary = "Hent png", description = "Dette kallet tar inn brevdataiden for å finne tilhørende png-sider med maskering.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@GetMapping(value = "/bestill/pngpages/{env}/{brevdataId}")
	public List<byte[]> pngMaskedPages(@PathVariable("env") String env, @PathVariable("brevdataId") Long brevdataId) throws Exception {

		MDC.put(MDCConstants.MDC_REQUEST_ID,"pngMaskedPages");
		List<byte[]> pngList = pngPages(env, brevdataId);
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Set<Mask> masks = brevdata.map(brev -> maskRepository.findAllByDokumentmal(brev.getDokumentmal()))
				.orElseThrow(() -> new EzbrevFunctionalException(String.format("%s Fant ikke brevdata med brevdataId=%s ",MDC.get(MDCConstants.MDC_REQUEST_ID),brevdataId)));

		List<byte[]> finalList = new ArrayList<>();
		for (int i = 0; i < pngList.size(); i++) {
			Set<Mask> tempSet = new HashSet<>();
			for (Mask mask : masks) {
				if (mask.getSidenr() == i) {
					tempSet.add(mask);
				}
			}
			finalList.add(maskPageService.maskPage(pngList.get(i), tempSet, MaskColor.LYS_BLACK));
		}
		log.info(String.format("%s har bestilt masked png bilder med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		return finalList;
	}

	public List<byte[]> pngPages(String env, Long brevdataId) throws Exception {

		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Bestill bestill = brevdata.map(brev -> Bestill.builder()
				.xml(brev.getXmlInnhold())
				.brevmal(brev.getDokumentmal().getDokumenttypeId().replaceAll("\\D+", ""))
				.rediger(false)
				.build()).orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%s ", brevdataId)));

		return pdfDokumentService.konverterPdfToImage(bestill(env, bestill).getDocument());
	}

	@Operation(summary = "Hent masker", description = "Dette kallet tar inn brevdataiden og sidenummeret for å finne tilhørende maskerte side.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content ),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})

	@GetMapping(value = "/bestill/masked/{brevdataId}/{page}/{env}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "maskedPage"}, percentiles = {0.5, 0.95})
	public byte[] maskedPage(@PathVariable("brevdataId") Long brevdataId,
							 @PathVariable("page") Integer page,
							 @PathVariable("env") String env) throws Exception {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Set<Mask> masks = brevdata.map(brev -> maskRepository.findAllByDokumentmal(brev.getDokumentmal())
				.stream()
				.filter(m -> Objects.equals(m.getSidenr(), page))
				.collect(toSet())).orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%s ", brevdataId)));
		byte[] fil = pngPages(env, brevdataId).get(page);
		return maskPageService.maskPage(fil, masks, MaskColor.LYS_BLACK);
	}

}