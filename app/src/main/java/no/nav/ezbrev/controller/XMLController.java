package no.nav.ezbrev.controller;


import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.to.Brevmals;
import no.nav.ezbrev.domain.to.LagreNyBrevdataFormat;
import no.nav.ezbrev.domain.to.UpdateBrevdataFormat;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import org.slf4j.MDC;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLController {

	private final BrevdataRepository brevdataRepository;
	private final DokumentmalRepository dokumentmalRepository;
	private final BrevpakkeRepository brevpakkeRepository;
	private final DokprodConsumer dokprodConsumer;
	private final MeterRegistry meterRegistry;

	public XMLController(BrevdataRepository brevdataRepository, DokumentmalRepository dokumentmalRepository,
						 BrevpakkeRepository brevpakkeRepository, DokprodConsumer dokprodConsumer, MeterRegistry meterRegistry) {
		this.brevdataRepository = brevdataRepository;
		this.dokumentmalRepository = dokumentmalRepository;
		this.brevpakkeRepository = brevpakkeRepository;
		this.dokprodConsumer = dokprodConsumer;
		this.meterRegistry = meterRegistry;


	}

	@ApiOperation(value = "Brevdata", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende png-sider.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@GetMapping(value = "/getbrevdatabyid/{brevdataID}")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevdataByBrevdataId"}, percentiles = {0.5, 0.95})
	public Brevdata getBrevdataByBrevdataId(@PathVariable("brevdataID") Long brevdataId)
			throws EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getBrevdataByBrevdataId");
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);

		if (brevdata.isPresent()) {
			log.info(String.format("%s har hentet brevdata fra databasen med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
			return brevdata.get();
		} else {
			log.warn(String.format("%s Fant ikke brevdata med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
			throw new EzbrevFunctionalException(String.format("%s Fant ikke brevdata med brevdataId=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		}

	}

	@PostMapping(value = "/{brevpakke}/getBrevdatasByDokumentmalIds")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevdatasByDokumentmals"}, percentiles = {0.5, 0.95})
	public List<Brevdata> getBrevdatasByDokumentmals(@PathVariable("brevpakke") String brevpakkeNavn,
													 @RequestBody Brevmals brevmals) throws EzbrevFunctionalException {
		EzbrevAssert.notEmpty(brevmals.getBrevmalIds(), "Ingen dokumentmaler ble sendt");
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getBrevdatasByDokumentmals");
		List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
		log.info(String.format("%s har motatt kall til å hent brevdata fra ezbrev database med brevpakkenavn=%s, brevmal=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevpakkeNavn, brevmals.getBrevmalIds()));
		List<Dokumentmal> dokumentmaler = new ArrayList<>();
		brevmals.getBrevmalIds().forEach(brevmal -> dokumentmaler.addAll(getDokumentmalsByBrevpakkelist(brevmal, brevpakker)));
		ArrayList<Brevdata> brevDatas = new ArrayList<>();
		dokumentmaler.stream().forEach(dokumentmal -> brevDatas.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));

		log.info(String.format("%s har hentet brevdata liste med brevdataId=%s, ", MDC.get(MDCConstants.MDC_REQUEST_ID), brevDatas.stream().map(brev -> brev.getBrevdataId())
				.collect(Collectors.toList())));
		return brevDatas.stream().map(brevdata -> Brevdata.builder()
				.brevdataId(brevdata.getBrevdataId())
				.beskrivelse(brevdata.getBeskrivelse())
				.dokumentmal(brevdata.getDokumentmal())
				.xmlInnhold(null).build())
				.filter(brevXml -> brevXml.getXmlInnhold() == null)
				.collect(Collectors.toList());
	}

	@GetMapping(value = "/{brevpakke}/{mal}/brevdata")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevdataByBrevpakkeAndDokumentmal"}, percentiles = {0.5, 0.95})
	public List<Brevdata> getBrevdataByBrevpakkeAndDokumentmal(@PathVariable("mal") String mal,
															   @PathVariable("brevpakke") String brevpakkeNavn) throws EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getBrevdataByBrevpakkeAndDokumentmal");
		List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
		EzbrevAssert.notNull(brevpakker,String.format("%s , Fant ikke brevpakker med mal=%s og brevpakkeNavn=%s",MDC.get(MDCConstants.MDC_REQUEST_ID),mal,brevpakkeNavn));
		List<Dokumentmal> dokumentmaler = getDokumentmalsByBrevpakkelist(mal, brevpakker);
		List<Brevdata> brevdatas = new ArrayList<>();
		if(dokumentmaler.size()!=0){
			dokumentmaler.stream().forEach(dokumentmal ->
					brevdatas.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));
			brevdatas.stream().forEach(brevdata -> brevdata.setXmlInnhold(null));
			log.info(String.format("%s har hentet brevdata list med mal=%s og brevpakkeNaven={%s}",
					MDC.get(MDCConstants.MDC_REQUEST_ID), mal, brevpakkeNavn));
			return brevdatas;

		} else {
			log.info(String.format("%s har fant ikke dokumentmaler for brevdata med  mal=%s og brevpakkeNavn=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), mal,brevpakkeNavn));
			throw new EzbrevFunctionalException(String.format("%s har fant ikke dokumentmaler for brevdata med mal=%s og brevpakkeNavn=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), mal,brevpakkeNavn));
		}



	}

	private List<Dokumentmal> getDokumentmalsByBrevpakkelist(@PathVariable("mal") String mal, List<Brevpakke> brevpakker) {
		List<Dokumentmal> dokumentmaler = new ArrayList<>();
		try {
			brevpakker.forEach(brevpakke -> {
				Dokumentmal dokumentmal = dokumentmalRepository.findFirstDokumentmalByDokumenttypeIdAndBrevpakke(mal, brevpakke);
				if (dokumentmal != null) {
					dokumentmaler.add(dokumentmal);
				}
			});
			return dokumentmaler;
		} catch (RuntimeException e){
			throw new RuntimeException(String.format("Fant ikke brevpakke med dokument mal=%s og brevpakke=%s",mal));

		}
	}

	@PostMapping(value = "/postbrevdata")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "postBrevdata"}, percentiles = {0.5, 0.95})
	public Brevdata postBrevdata(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat) throws EzbrevFunctionalException, EzbrevTechnicalException {
		assertLagreNyBrevdataFormatHasNecessaryAttributes(lagreNyBrevdataFormat);
		MDC.put(MDCConstants.MDC_REQUEST_ID, "postBrevdata");
		try {
			Brevdata brevdata = brevdataRepository.findBrevdataByBeskrivelse(lagreNyBrevdataFormat.getBeskrivelse());
			if (brevdata != null) {
				log.warn(String.format("%s feilet: Fant med samme brevdata i databasen, brevdataId=%s dokumentmal=%s, brevpakkenavn=%s",
						MDC.get(MDCConstants.MDC_REQUEST_ID), brevdata.getBrevdataId(), lagreNyBrevdataFormat.dokumentmal, lagreNyBrevdataFormat.brevpakkenavn));
				throw new EzbrevFunctionalException("Et innslag med samme beskrivelse finnes allerede i databasen", HttpStatus.CONFLICT);
			}
		} catch (IncorrectResultSizeDataAccessException e) {
			log.warn(String.format("%s feilet: Fant To eller flere innslag med samme beskrivelse finnes allerede i databasen, dokumentmal=%s, brevpakkenavn=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), lagreNyBrevdataFormat.dokumentmal, lagreNyBrevdataFormat.brevpakkenavn));
			throw new EzbrevFunctionalException("To eller flere innslag med samme beskrivelse finnes allerede i databasen. Vennligst rydd opp!", HttpStatus.CONFLICT);
		}

		try {
			dokprodConsumer.createDomElement(lagreNyBrevdataFormat.getXml());
		} catch (IllegalStateException e) {
			log.warn(String.format("%s feilet: Ugydig XML med feilmelding=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s feilet: Ugydig XML med feilmelding=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()), e, HttpStatus.BAD_REQUEST);
		}

		String navn = lagreNyBrevdataFormat.getBrevpakkenavn();
		Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByNavn(lagreNyBrevdataFormat.brevpakkenavn);
		if (brevpakke == null) {
			brevpakke = createAndSaveNewBrevpakke(navn);
		}

		String dokumenttypeId = lagreNyBrevdataFormat.getDokumentmal();
		Dokumentmal dokumentmal = dokumentmalRepository.findFirstDokumentmalByDokumenttypeIdAndBrevpakke(dokumenttypeId, brevpakke);
		if (dokumentmal == null) {
			dokumentmal = createAndSaveNewDokumentmal(lagreNyBrevdataFormat, brevpakke);
		}

		try {
			Brevdata response = createAndSaveNewBrevdata(lagreNyBrevdataFormat, dokumentmal);
			log.info(String.format("Ny brevdata med brevdataId=%s, dokumentmalId=%s og brevpakkeId=%s lagret i databasen", response
					.getBrevdataId(), response.getDokumentmal().getDokumentmalId(), response.getDokumentmal()
					.getBrevpakke()
					.getBrevpakkeId()));
			return response;
		} catch (Exception e) {
			log.warn(String.format("%s oppstod en feil under forsøk på å lagre til databasen med brevpakkenavn=%s,title=%s og Feilmelding: %s", MDC.get(MDCConstants.MDC_CALL_ID),
					lagreNyBrevdataFormat.brevpakkenavn, lagreNyBrevdataFormat.getTittel(), e.getMessage()));
			throw new EzbrevTechnicalException(String.format("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon. Feilmelding: %s", e
					.getMessage()));
		}
	}

	@PostMapping(value = "/updatebrevdata")
	@Transactional
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "updateBrevdata"}, percentiles = {0.5, 0.95})
	public Brevdata updateBrevdata(@RequestBody UpdateBrevdataFormat updateBrevdataFormat)
			throws EzbrevFunctionalException, EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "updateBrevdata");
		EzbrevAssert.notNull(updateBrevdataFormat.getBrevdataId(), "Kan ikke oppdatatere brevdata, må ha brevdataId");
		EzbrevAssert.hasText(updateBrevdataFormat.getXml(), "Kan ikke oppdatatere brevdata, må ha Xml");
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(updateBrevdataFormat.getBrevdataId());
		EzbrevAssert.notNull(brevdata, String.format("Finner ikke eksisterende brevdata med brevdataID =%s ", updateBrevdataFormat.getBrevdataId()));

		try {
			dokprodConsumer.createDomElement(updateBrevdataFormat.getXml());
		} catch (IllegalStateException e) {
			log.warn(String.format("%s Ugyldig XML med feilmelding=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s Ugyldig XML med feilmelding=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()), e, HttpStatus.BAD_REQUEST);
		}

		brevdata.get().setXmlInnhold(updateBrevdataFormat.getXml());
		if (updateBrevdataFormat.getBeskrivelse() != null) {
			brevdata.get().setBeskrivelse(updateBrevdataFormat.getBeskrivelse());
		}
		try {
			Brevdata response = brevdataRepository.save(brevdata.get());
			log.info(String.format("Brevdata med brevdataId=%s, dokumentmalId=%s og brevpakkeId=%s oppdatert", response.getBrevdataId(), response
					.getDokumentmal().getDokumentmalId(), response.getDokumentmal().getBrevpakke().getBrevpakkeId()));
			return response;
		} catch (Exception e) {
			log.warn(String.format("Det oppstod en feil under forsøk på å lagre til databasen. Feilmelding: %s", e.getMessage()), e);
			throw new EzbrevTechnicalException(String.format("Det oppstod en feil under forsøk på å lagre til databasen. Feilmelding: %s", e
					.getMessage()), e);
		}
	}

	private Brevdata createAndSaveNewBrevdata(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat, Dokumentmal dokumentmal) {

		return brevdataRepository.save(Brevdata.builder()
				.beskrivelse(lagreNyBrevdataFormat.getBeskrivelse())
				.xmlInnhold(lagreNyBrevdataFormat.getXml())
				.dokumentmal(dokumentmal)
				.build());
	}

	private Dokumentmal createAndSaveNewDokumentmal(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat, Brevpakke brevpakke) {

		return dokumentmalRepository.save(Dokumentmal.builder()
				.tittel(lagreNyBrevdataFormat.tittel)
				.redigerbar(lagreNyBrevdataFormat.isRedigerbar())
				.brevpakke(brevpakke)
				.malId(UUID.randomUUID().toString())
				.build());
	}

	private Brevpakke createAndSaveNewBrevpakke(String navn) {
		return brevpakkeRepository.save(Brevpakke.builder().navn(navn).build());
	}

	private void assertLagreNyBrevdataFormatHasNecessaryAttributes(LagreNyBrevdataFormat lagreNyBrevdataFormat) throws EzbrevFunctionalException {
		EzbrevAssert.notNull(lagreNyBrevdataFormat.getDokumentmal(), "Kan ikke lagre brevdata. Mangler dokumentmal");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getBeskrivelse(), "Kan ikke lagre brevdata. Mangler beskrivelse");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getXml(), "Kan ikke lagre brevdata. Mangler XML");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getBrevpakkenavn(), "Kan ikke lagre brevdata. Mangler Brevpakkenavn");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getTittel(), "Kan ikke lagre brevdata. Mangler Tittel");
	}
}
