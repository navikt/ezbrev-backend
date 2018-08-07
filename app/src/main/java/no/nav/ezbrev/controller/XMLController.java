package no.nav.ezbrev.controller;


import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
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
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLController {

	@Inject
	private BrevdataRepository brevdataRepository;
	@Inject
	private DokumentmalRepository dokumentmalRepository;
	@Inject
	private BrevpakkeRepository brevpakkeRepository;
	@Inject
	private DokprodConsumer dokprodConsumer;

	@ApiOperation(value = "Brevdata", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende png-sider.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@GetMapping(value = "/getbrevdatabyid/{brevdataID}")
	public @ResponseBody
	Brevdata getBrevdataByBrevdataId(@PathVariable("brevdataID") Long brevdataId)
			throws EzbrevFunctionalException {
		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, "Finner ikke brevdata med brevdataId = " + brevdataId);
		return brevdata;
	}

	@PostMapping(value = "/{brevpakke}/getBrevdatasByDokumentmalIds")
	public @ResponseBody
	ArrayList<Brevdata> getBrevdatasByDokumentmals(@PathVariable("brevpakke") String brevpakkeNavn,
												   @RequestBody Brevmals brevmals) throws EzbrevFunctionalException {
		EzbrevAssert.notEmpty(brevmals.getBrevmalIds(), "Ingen dokumentmaler ble sendt");
		List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
		List<Dokumentmal> dokumentmaler = new ArrayList<>();
		brevmals.getBrevmalIds().forEach(brevmal -> dokumentmaler.addAll(getDokumentmalsByBrevpakkelist(brevmal, brevpakker)));
		ArrayList<Brevdata> brevdata = new ArrayList<>();
		dokumentmaler.stream().filter(dokumentmal -> StringUtils.isNumeric(dokumentmal.getDokumenttypeId())).forEach(dokumentmal -> brevdata.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));
		brevdata.forEach(x -> {
			x.setXmlInnhold(null);
		});
		return brevdata;
	}

	@GetMapping(value = "/{brevpakke}/{mal}/brevdata")
	public @ResponseBody
	List<Brevdata> getBrevdataByBrevpakkeAndDokumentmal(@PathVariable("mal") String mal,
														@PathVariable("brevpakke") String brevpakkeNavn) {
		List<Brevpakke> brevpakker = brevpakkeRepository.findAllByNavn(brevpakkeNavn);
		List<Dokumentmal> dokumentmaler = getDokumentmalsByBrevpakkelist(mal, brevpakker);
		List<Brevdata> brevdata = new ArrayList<>();
		dokumentmaler.stream().filter(dokumentmal -> StringUtils.isNumeric(dokumentmal.getDokumenttypeId())).forEach(dokumentmal -> brevdata.addAll(brevdataRepository.findAllByDokumentmal(dokumentmal)));
		brevdata.forEach(x -> {
			x.setXmlInnhold(null);
		});
		return brevdata;
	}

	private List<Dokumentmal> getDokumentmalsByBrevpakkelist(@PathVariable("mal") String mal, List<Brevpakke> brevpakker) {
		List<Dokumentmal> dokumentmaler = new ArrayList<>();
		brevpakker.stream().forEach(brevpakke -> {
			Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumenttypeIdAndBrevpakke(mal, brevpakke);
			if (dokumentmal != null &&  StringUtils.isNumeric(dokumentmal.getDokumenttypeId())) {
				dokumentmaler.add(dokumentmal);
			}
		});
		return dokumentmaler;
	}

	@PostMapping(value = "/postbrevdata")
	public @ResponseBody
	Brevdata postBrevdata(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat) throws EzbrevFunctionalException, EzbrevTechnicalException {
		assertLagreNyBrevdataFormatHasNecessaryAttributes(lagreNyBrevdataFormat);

		try {
			Brevdata brevdata = brevdataRepository.findBrevdataByBeskrivelse(lagreNyBrevdataFormat.getBeskrivelse());
			if (brevdata != null) {
				throw new EzbrevFunctionalException("Et innslag med samme beskrivelse finnes allerede i databasen", HttpStatus.CONFLICT);
			}
		} catch (IncorrectResultSizeDataAccessException e) {
			throw new EzbrevFunctionalException("To eller flere innslag med samme beskrivelse finnes allerede i databasen. Vennligst rydd opp!", HttpStatus.CONFLICT);
		}

		try {
			dokprodConsumer.createDomElement(lagreNyBrevdataFormat.getXml());
		} catch (IllegalStateException e) {
			log.warn(e.getMessage(), e);
			throw new EzbrevFunctionalException(e.getMessage(), e, "Ugyldig XML", HttpStatus.BAD_REQUEST);
		}

		String navn = lagreNyBrevdataFormat.getBrevpakkenavn();
		Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByNavnAndLeveranseAndBrevpakkeVersjon(lagreNyBrevdataFormat.brevpakkenavn, "Ikke i bruk", "Ikke i bruk");
		if (brevpakke == null) {
			brevpakke = createAndSaveNewBrevpakke(navn);
		}

		String dokumenttypeId = lagreNyBrevdataFormat.getDokumentmal();
		Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumenttypeIdAndBrevpakke(dokumenttypeId, brevpakke);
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
			log.warn(String.format("Det oppstod en feil under forsøk på å lagre til databasen. Feilmelding: %s", e.getMessage()), e);
			throw new EzbrevTechnicalException(String.format("Det oppstod en feil under forsøk på å lagre til databasen. Se Kibana for mer informasjon. Feilmelding: %s", e
					.getMessage()), e);
		}


	}

	@PostMapping(value = "/updatebrevdata")
	public @ResponseBody
	Brevdata updateBrevdata(@RequestBody UpdateBrevdataFormat updateBrevdataFormat)
			throws EzbrevFunctionalException, EzbrevTechnicalException {
		EzbrevAssert.notNull(updateBrevdataFormat.getBrevdataId(), "Kan ikke oppdatatere brevdata, må ha brevdataId");
		EzbrevAssert.hasText(updateBrevdataFormat.getXml(), "Kan ikke oppdatatere brevdata, må ha Xml");

		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(updateBrevdataFormat.getBrevdataId());
		EzbrevAssert.notNull(brevdata, "Finner ikke eksisterende brevdata med brevdataID = " + updateBrevdataFormat.getBrevdataId());

		try {
			dokprodConsumer.createDomElement(updateBrevdataFormat.getXml());
		} catch (IllegalStateException e) {
			log.warn(e.getMessage(), e);
			throw new EzbrevFunctionalException(e.getMessage(), e, "Ugyldig XML", HttpStatus.BAD_REQUEST);
		}

		brevdata.setXmlInnhold(updateBrevdataFormat.getXml());
		if (updateBrevdataFormat.getBeskrivelse() != null) {
			brevdata.setBeskrivelse(updateBrevdataFormat.getBeskrivelse());
		}
		try {
			Brevdata response = brevdataRepository.save(brevdata);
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
		Brevdata brevdata = new Brevdata();
		brevdata.setBeskrivelse(lagreNyBrevdataFormat.getBeskrivelse());
		brevdata.setXmlInnhold(lagreNyBrevdataFormat.getXml());
		brevdata.setLogiskId("Ikke i bruk");
		brevdata.setDokumentmal(dokumentmal);
		brevdataRepository.save(brevdata);
		return brevdata;
	}

	private Dokumentmal createAndSaveNewDokumentmal(@RequestBody LagreNyBrevdataFormat lagreNyBrevdataFormat, Brevpakke brevpakke) {
		Dokumentmal dokumentmal = new Dokumentmal();
		dokumentmal.setDokumenttypeId(lagreNyBrevdataFormat.getDokumentmal());
		dokumentmal.setTittel(lagreNyBrevdataFormat.getTittel());
		dokumentmal.setRedigerbar(lagreNyBrevdataFormat.isRedigerbar());
		dokumentmal.setBrevpakke(brevpakke);
		dokumentmal.setMalId(UUID.randomUUID().toString()); //This have to be unique
		return dokumentmalRepository.save(dokumentmal);
	}

	private Brevpakke createAndSaveNewBrevpakke(String navn) {
		Brevpakke brevpakke = new Brevpakke();
		brevpakke.setNavn(navn);
		brevpakke.setLeveranse("Ikke i bruk");
		brevpakke.setBrevpakkeVersjon("Ikke i bruk");
		brevpakke.setBrevpakkeSorterbarVersjon("Ikke i bruk");
		brevpakkeRepository.save(brevpakke);
		return brevpakke;
	}

	private void assertLagreNyBrevdataFormatHasNecessaryAttributes(LagreNyBrevdataFormat lagreNyBrevdataFormat) throws EzbrevFunctionalException {
		EzbrevAssert.notNull(lagreNyBrevdataFormat.getDokumentmal(), "Kan ikke lagre brevdata. Mangler dokumentmal");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getBeskrivelse(), "Kan ikke lagre brevdata. Mangler beskrivelse");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getXml(), "Kan ikke lagre brevdata. Mangler XML");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getBrevpakkenavn(), "Kan ikke lagre brevdata. Mangler Brevpakkenavn");
		EzbrevAssert.hasText(lagreNyBrevdataFormat.getTittel(), "Kan ikke lagre brevdata. Mangler Tittel");
	}
}
