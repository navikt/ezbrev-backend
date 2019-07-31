package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.MaskReply;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import no.nav.ezbrev.security.internal.ApplicationRole;
import no.nav.ezbrev.security.internal.SecureAdmin;
import no.nav.ezbrev.security.internal.User;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.transaction.Transactional;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;

@RestController
@RequestMapping("rest/admin")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
@Transactional
public class AdminController {

	private final BrevdataRepository brevdataRepository;
	private final BrevpakkeRepository brevpakkeRepository;
	private final MaskRepository maskRepository;
	private final DokumentVariantRepository dokumentVariantRepository;
	private final DokumentmalRepository dokumentmalRepository;
	private final FilinfoRepository filinfoRepository;
	private final BestillController bestillController;

	public AdminController(BrevdataRepository brevdataRepository, BrevpakkeRepository brevpakkeRepository, MaskRepository maskRepository, DokumentVariantRepository dokumentVariantRepository, DokumentmalRepository dokumentmalRepository,
						   FilinfoRepository filinfoRepository, BestillController bestillController) {
		this.brevdataRepository = brevdataRepository;
		this.brevpakkeRepository = brevpakkeRepository;
		this.maskRepository = maskRepository;
		this.dokumentVariantRepository = dokumentVariantRepository;
		this.dokumentmalRepository = dokumentmalRepository;
		this.filinfoRepository = filinfoRepository;
		this.bestillController = bestillController;
	}

	@GetMapping(value = "/isAdmin")
	public Boolean isUserAdmin() {
		MDC.put(MDCConstants.USER_ID,"isUserAdmin");
		log.info(String.format("%s har mottat kall til bekrefte at brukeren er Admin",MDCConstants.USER_ID));
		return User.getUser().getRoles().contains(ApplicationRole.ROLE_ADMIN.name());
	}

	@GetMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "findMasksForDokumentmal"}, percentiles = {0.5, 0.95})
	public List<Mask> findMasksForDokumentmal(@PathVariable("dokumenttypeId") String dokumenttypeId) throws EzbrevFunctionalException {

		MDC.put(MDCConstants.MDC_REQUEST_ID, "findMasksForDokumentmal");
		Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(getDokumentIdfromDokumenttypeId(dokumenttypeId));
		EzbrevAssert.notNull(dokumentmal, String.format("Finner ikke dokumentmal med dokumenttypeId=%s ", dokumenttypeId));
		log.info(String.format("%s har mottat kall om å hente masks for dokumentmal med dokumenttypeId=%s", MDC.get(MDCConstants.MDC_CALL_ID), dokumenttypeId));
		List<Mask> masks = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmal));
		log.info(String.format("%s har fått masks for dokumentmal med dokumentmalId=%s og dokumenttypeId=%s", MDC
				.get(MDCConstants.MDC_REQUEST_ID), dokumentmal.getDokumentmalId(), dokumenttypeId));
		return masks;
	}


	@GetMapping(value = "/brevdata/{brevdataId}/masks")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "hentMasksForBrevdataAndGroupBySideNr"}, percentiles = {0.5, 0.95})
	public Map<Integer, List<Mask>> hentMasksForBrevdataAndGroupBySideNr(@PathVariable("brevdataId") Long brevdataId)
			throws EzbrevFunctionalException {

		MDC.put(MDCConstants.MDC_REQUEST_ID, "hentMasksForBrevdataAndGroupBySideNr");
		log.info(String.format("%s har mottat kall om å hente masks for brevdata med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		Long dokumentmalId = dokumentVariantRepository.findDokumentIdByBrevdataId(brevdataId);
		EzbrevAssert.notNull(dokumentmalId, "Finner ikke tilhørende dokumentmal til brevdata med brevdataId = " + brevdataId);
		List<Mask> maskList = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId)));
		log.info(String.format("%s har hentet masks for brevdata med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdataId));
		return maskList.stream().collect(groupingBy(Mask::getSidenr));
	}

	@SecureAdmin
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping(value = "/dokumentmal/{dokumenttypeId}/masks")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "saveMask"}, percentiles = {0.5, 0.95})
	public Mask saveMask(@RequestBody Mask mask,
						 @PathVariable("dokumenttypeId") String dokumenttypeId) throws EzbrevFunctionalException, EzbrevTechnicalException {

		MDC.put(MDCConstants.MDC_REQUEST_ID, "saveMask");
		log.info(String.format("%s har mottat kall til å lagre ezbrev dokument i databasen for dokumenttypeId=%s", MDC
				.get(MDCConstants.MDC_REQUEST_ID), dokumenttypeId));
		assertMaskBrevDataForAttributes(mask);
		mask.arrange();
		EzbrevAssert.notNull(dokumenttypeId, "DokumenttypeId kan ikke være null");
		Long dokumentmalId = getDokumentIdfromDokumenttypeId(dokumenttypeId);
		Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
		EzbrevAssert.notNull(censorDokumentmal, String.format("Finner ikke dokumentmal med dokumenttypeId=%s ", dokumenttypeId));

		try {

			log.info(String.format("%s har lagret dokument mask i databasen. dokumenttypeId=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID), dokumenttypeId));
			return maskRepository.save(mask);
		} catch (Exception e) {
			log.warn("Det oppstod en feil under forsøk på å lagre til databasen", e);
			throw new EzbrevTechnicalException(String.format("%s oppstod en feil under forsøk på å lagre til database med dokumenttypeId=%s, dokumentmalId=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_CALL_ID), dokumenttypeId, dokumentmalId, e.getMessage()));
		}
	}

	@ApiOperation(value = "Legge til maske", notes = "Dette kallet tar inn brevdataId og miljøet det er i, samt den nye masken. Deretter returneres den nye siden med maskeringen nå markert.")
	@SecureAdmin
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping(value = "/brevdata/{brevdataId}/masks/{env}")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "saveMaskForBrevData"}, percentiles = {0.5, 0.95})
	public MaskReply saveMaskForBrevdata(@RequestBody @Validated Mask mask,
										 @PathVariable("brevdataId") Long brevdataId,
										 @PathVariable("env") String env) throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {

		MDC.put(MDCConstants.MDC_REQUEST_ID,"saveMaskForBrevdata");
		assertMaskBrevDataForAttributes(mask);
		mask.arrange();

		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Long dokumentmalId = brevdata.map(brev -> brev.getDokumentmal().getDokumentmalId())
				.orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%s", brevdataId)));

		Dokumentmal censorDokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentmalId);
		mask.setDokumentmal(censorDokumentmal);
		try {
			maskRepository.save(mask);
			log.info(String.format("%s har lagt mask til databasen med brevdataId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID),brevdataId));
		} catch (Exception e) {
			log.warn(String.format("%s feilet å lagre maskering til databasen med brevdataId=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID),brevdataId, e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s feilet å lagre maskering til databasen med brevdataId=%s og feilmelding=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID),brevdataId, e.getMessage()), e);
		}
		return MaskReply.builder().png(bestillController.maskedPage(brevdataId, mask.getSidenr(), env)).build();
	}

	@SecureAdmin
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping(value = "/brevpakke/{brevpakkeId}/")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "changeLeveranseNavn"}, percentiles = {0.5, 0.95})
	public void changeLeveranseNavn(@PathVariable("brevpakkeId") Long brevpakkeId) throws EzbrevTechnicalException, EzbrevFunctionalException {
		Brevpakke brevpakke = brevpakkeRepository.findBrevpakkeByBrevpakkeId(brevpakkeId);
		EzbrevAssert.notNull(brevpakke, "Fant ingen brevpakke med brevpakkeID = " + brevpakkeId);
		try {
			brevpakkeRepository.save(brevpakke);
		} catch (Exception e) {
			log.warn(String.format("%s oppstod en feil under forsøk på å lagre til databasen med brevpakkeId=%s og feilmelding=%s", MDC.get(MDCConstants.MDC_CALL_ID), brevpakkeId, e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s oppstod en feil under forsøk på å lagre til databasen med brevpakkeId=%s og feilmelding=%s", MDC.get(MDCConstants.MDC_CALL_ID), brevpakkeId, e.getMessage()), e);
		}
	}

	@ApiOperation(value = "Slette brevdata", notes = "Dette kallet tar inn brevdataId og sletter den brevdataen.")
	@SecureAdmin
	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping(value = "/brevdata/{brevdataId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "deleteBrevdata"}, percentiles = {0.5, 0.95})
	public void deleteBrevdata(@PathVariable("brevdataId") Long brevdataId)
			throws EzbrevFunctionalException, EzbrevTechnicalException {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		EzbrevAssert.notNull(brevdata, "Fant ingen brevdata med brevdataId = " + brevdataId);
		Dokumentvariant godkjent = brevdata.map(brev -> dokumentVariantRepository.findDokumentvariantByBrevdata(brev))
				.orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ikke brev med brevdataId=%s", brevdataId)));

		if (godkjent != null) {
			try {
				dokumentVariantRepository.delete(godkjent);
			} catch (Exception e) {
				log.warn(String.format("%s oppstod en feil under forsøk på sletting i dokumentvariantdatabasen med brevdataId=%s og feilmelding=%s",
						MDC.get(MDCConstants.MDC_CALL_ID), brevdataId, e.getMessage()));
				throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i dokumentvariantdatabasen. Se Kibana for mer informasjon", e);
			}
			if (filinfoRepository.findAllByDokumentvariant(godkjent) != null) {
				try {
					filinfoRepository.deleteAllByDokumentvariant(godkjent);
				} catch (Exception e) {
					log.warn("Det oppstod en feil under forsøk på sletting under forsøk på filinfodatabasen", e);
					throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i filinfodatabasen. Se Kibana for mer informasjon", e);
				}
			}
		}
		try {
			brevdataRepository.deleteBrevdataByBrevdataId(brevdataId);
		} catch (Exception e) {
			log.warn("Det oppstod en feil i sletting under forsøk på brevdata-databasen", e);
			throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting i brevdata-databasen. Se Kibana for mer informasjon", e);
		}
	}

	@SecureAdmin
	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping(value = "/mask/{maskId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "deleteMask"}, percentiles = {0.5, 0.95})
	public void deleteMask(@PathVariable("maskId") Long maskId) throws EzbrevTechnicalException, EzbrevFunctionalException {
		Optional<Mask> maskOptional = maskRepository.findMaskByMaskId(maskId);
		try {
			MDC.put(MDCConstants.MDC_REQUEST_ID, "deleteMask");
			log.info(String.format("%s har mottat kall til å slette mask med maskId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), maskId));
			if (!maskOptional.isPresent()) {
				throw new EzbrevFunctionalException(String.format("%s har ikke fant maskering med maskId=%s ", MDC.get(MDCConstants.MDC_REQUEST_ID), maskId));
			}
			log.info(String.format("%s har mottat kall til å slette mask med maskId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), maskId));
			maskRepository.deleteMaskByMaskId(maskId);
			log.info(String.format("%s har slettet ezbrev masking med maskId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID),maskId));
		} catch (Exception e) {
			log.warn(String.format(" %s oppstod en feil under forsøk på sletting av maskering i databasen med maskId=%s,  feilmelding=%s", MDC.get(MDCConstants.MDC_CALL_ID), maskId, e.getMessage()));
			throw new EzbrevTechnicalException(String.format(" %s oppstod en feil under forsøk på sletting av maskering i databasen med maskId=%s,  feilmelding=%s",
					MDC.get(MDCConstants.MDC_CALL_ID), maskId, e.getMessage()));
		}
	}

	@ApiOperation(value = "Slette masker", notes = "Dette kallet tar inn brevdataId og miljøet det er i, og sletter alle maskeringer som tilhører brevdatas dokumentmal. Deretter sendes det nye dokumentet - nå uten maskering.")
	@SecureAdmin
	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping(value = "/brevdata/{brevdataId}/masks/{env}")
	@ResponseBody
	@Monitor(value = "ezbrev_request",extraTags = {"process_code","deleteMasksForBrevdata"},percentiles = {0.5,0.95})
	public List<byte[]> deleteMasksForBrevdata(@PathVariable("brevdataId") Long brevdataId,
										@PathVariable("env") String env) throws EzbrevFunctionalException, EzbrevTechnicalException {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Dokumentmal dokumentmal = brevdata.map(brev -> brev.getDokumentmal())
				.orElseThrow(() -> new EzbrevFunctionalException(String.format("Fant ikke brev med brevdataId=%s", brevdataId)));
		try {
			MDC.put(MDCConstants.MDC_REQUEST_ID,"deleteMasksForBrevdata");
			log.info(String.format("%s har mottat kall til å slette masks for brecdata med env=%s, brevdataId=%s og dokumentmalId=%s",MDC
					.get(MDCConstants.MDC_REQUEST_ID),env,brevdataId,dokumentmal.getDokumentmalId()));
			maskRepository.deleteMasksByDokumentmal(dokumentmal);
			log.info(String.format("%s har slettet masks for brevdata med env=%s, brevdataId=%s og dokumentmalId=%s",MDC
					.get(MDCConstants.MDC_REQUEST_ID),env,brevdataId,dokumentmal.getDokumentmalId()));
			return bestillController.pngPages(env, brevdataId);
		} catch (Exception e) {
			log.warn("Det oppstod en feil under forsøk på sletting av maskeringer i databasen", e);
			throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på sletting av maskeringer i databasen. Se Kibana for mer informasjon", e);
		}
	}

	//Denne funksjonen finner den nyligste dokumentmalId-en basert på dokumenttypeId. Dette er nødvendig siden frontend kun har dokumenttypeId,
	//noe som ikke er unik i Ezbrev databasen. Helst vil en at frontend sender brevdataId eller annet unike id-er.
	private Long getDokumentIdfromDokumenttypeId(String dokumenttypeId) {
		List<Long> dokumentmalIdList = dokumentmalRepository.findDokumentmalIdBydokumenttypeId(dokumenttypeId);


		return dokumentmalIdList.size() == 1 ? dokumentmalIdList.get(0) : dokumentmalRepository.findOpprettetDatoBydokumenttypeId(dokumenttypeId);

	}

	private void assertMaskBrevDataForAttributes(Mask mask) throws EzbrevFunctionalException {

		EzbrevAssert.notNull(mask.getXStart(), "Kan ikke lagre maskering. Mangler x_start");
		EzbrevAssert.notNull(mask.getXSlutt(), "Kan ikke lagre maskering. Mangler x_slutt");
		EzbrevAssert.notNull(mask.getYStart(), "Kan ikke lagre maskering. Mangler y_start");
		EzbrevAssert.notNull(mask.getYSlutt(), "Kan ikke lagre maskering. Mangler y_slutt");
		EzbrevAssert.notNull(mask.getSidenr(), "Kan ikke lagre maskering. Mangler sidenummer");

	}

}
