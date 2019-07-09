package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.MaskColor;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.pdf.service.PdfService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.slf4j.MDC;
import org.springframework.cache.annotation.Cacheable;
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
import java.util.Set;

import static java.util.stream.Collectors.toSet;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class BestillController {

	private final HentDokumentConsumer hentDokumentConsumer;
	private final BrevdataRepository brevdataRepository;
	private final DokprodConsumer dokprodConsumer;
	private final PdfService pdfService;
	private final MaskRepository maskRepository;
	private final PdfDokumentProdusertService pdfDokumentService;

	public BestillController(HentDokumentConsumer hentDokumentConsumer, BrevdataRepository brevdataRepository,
							 DokprodConsumer dokprodConsumer, PdfService pdfService, MaskRepository maskRepository, PdfDokumentProdusertService pdfDokumentService) {
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.brevdataRepository = brevdataRepository;
		this.dokprodConsumer = dokprodConsumer;
		this.pdfService = pdfService;
		this.maskRepository = maskRepository;
		this.pdfDokumentService = pdfDokumentService;
	}

	@GetMapping(value = "/brev/{env}/{journalpostId}/{dokumentId}")
	public BestillResponse getBrev(@PathVariable("env") String env, @PathVariable("journalpostId") String journalpostId, @PathVariable("dokumentId") String dokumentId) throws EzbrevFunctionalIoException {
		log.info(String.format("%s henter brev med journalpostId=%s, dokumentId=%s og env=%s",MDC.get(MDCConstants.CONSUMER_ID),journalpostId,dokumentId,env));
		return hentDokumentConsumer.getDokument(journalpostId, dokumentId, env);
	}

	@ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevet som blir produsert blir deretter returnert.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@PostMapping(value = "/bestill/{env}")
	public @ResponseBody
	BestillResponse bestill(@PathVariable("env") String env, @RequestBody Bestill bestill) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
		EzbrevAssert.hasText(bestill.getBrevmal(), "mangler brevmal");
		EzbrevAssert.hasText(bestill.getXml(), "mangler xml");
		return dokprodConsumer.bestill(env, bestill);
	}

	@ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevdata med gitt id hentes fra databasen. Kun journalpostId og dokumentInfoId returneres.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})

	@PostMapping(value = "/bestillutendokument/{env}/{brevdataId}")
	public @ResponseBody
	JournalPostDokumentInfo bestillUtenDokument(@PathVariable("env") String env, @PathVariable("brevdataId") Long brevdataId, @RequestBody Bestill bestill) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {

		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, String.format("Fant ikke brevdata med gitt brevdataId=%s.",brevdataId));
		log.info(String.format("Fant brevdata med brevdataId=%s",brevdataId));
		bestill.setXml(brevdata.getXmlInnhold());
		return dokprodConsumer.produserBrev(bestill, env);
	}

	@ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
			"produsere brevet. Brevdata med gitt id hentes fra databasen. Brevet som blir produsert blir deretter returnert.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@PostMapping(value = "/bestill/{env}/{brevdataId}")
	public BestillResponse bestillBrevdata(@PathVariable("env") String env, @PathVariable("brevdataId") Long brevdataId, @RequestBody Bestill bestill) throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.hasText(bestill.getBrevmal(), String.format("Mangler brevmal med journalpostId=%s og brevdataId=%s.",bestill.getJournalpostId(),brevdataId));
		EzbrevAssert.notNull(brevdata, String.format("Fant ikke brevdata med gitt brevdataId=%s.",brevdataId));
		log.info(String.format("%s bestilt brev med env=%s og brevddataId=%s", MDC.get(MDCConstants.CONSUMER_ID),env,brevdataId));
		bestill.setXml(brevdata.getXmlInnhold());
		return bestill(env, bestill);
	}

	@ApiOperation(value = "Hent png", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende png-sider med maskering.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@GetMapping(value = "/bestill/pngpages/{env}/{brevdataId}")
	public List<byte[]> pngMaskedPages(@PathVariable("env") String env, @PathVariable("brevdataId") Long brevdataId) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
		List<byte[]> pngList = pngPages(env, brevdataId);
		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = " + brevdataId);
		Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal());

		List<byte[]> finalList = new ArrayList<>();
		for (int i = 0; i < pngList.size(); i++) {
			Set<Mask> tempSet = new HashSet<>();
			for (Mask mask : masks) {
				if (mask.getSidenr() == i) {
					tempSet.add(mask);
				}
			}
			finalList.add(pdfService.maskPage(pngList.get(i), tempSet, MaskColor.LYS_BLACK));
		}
		return finalList;
	}

	public List<byte[]> pngPages(String env, Long brevdataId) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {

		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = " + brevdataId);
		Bestill bestill = Bestill.builder()
				.xml(brevdata.getXmlInnhold())
				.rediger(false)
				.build();

		return pdfDokumentService.konverterPdfToImage( bestill(env, bestill).getDocument());
	}

	@ApiOperation(value = "Hent masker", notes = "Dette kallet tar inn brevdataiden og sidenummeret for å finne tilhørende maskerte side.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@GetMapping(value = "/bestill/masked/{brevdataId}/{page}/{env}")
	public byte[] maskedPage(@PathVariable("brevdataId") Long brevdataId, @PathVariable("page") Integer page, @PathVariable("env") String env) throws IOException, EzbrevFunctionalException, EzbrevTechnicalException {
		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = " + brevdataId);
		Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal())
				.stream()
				.filter(m -> Objects.equals(m.getSidenr(), page))
				.collect(toSet());
		byte[] fil = pngPages(env, brevdataId).get(page);
		return pdfService.maskPage(fil, masks,MaskColor.LYS_BLACK);
	}

}