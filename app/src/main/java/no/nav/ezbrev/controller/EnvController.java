package no.nav.ezbrev.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.dokkat.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.domain.to.BrevpakkeVersion;
import no.nav.ezbrev.domain.to.DokkatTo;
import no.nav.ezbrev.domain.to.DokumenttypeInfoToInternal;
import no.nav.ezbrev.domain.to.InfoFrontend;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class EnvController {

	private static final String VERA_VERSION_URL = "https://vera.intern.nav.no/api/v1/deploylog?onlyLatest=true&filterUndeployed=true&application=%s&environment=%s";

	private final DokumentkatalogAdminRestConsumer dokumentkatalogAdmin;
	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;
	private final RestTemplate restTemplate;

	private final EnumMap<Environment, Boolean> veraFailed = new EnumMap<>(Environment.class);

	public EnvController(DokumentkatalogAdminRestConsumer dokumentkatalogAdmin, MultiEnvironmentServiceLookup multiEnvironmentServiceLookup, RestTemplate restTemplate) {
		this.dokumentkatalogAdmin = dokumentkatalogAdmin;
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
		this.restTemplate = restTemplate;
	}

	@GetMapping(value = "/dokumenttypeinfo/{dokumenttypeid}/{env}")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getDokumenttypeInfo"}, percentiles = {0.5, 0.95})
	public DokumenttypeInfoToInternal getDokumenttypeInfo(@PathVariable String dokumenttypeid,
														  @PathVariable String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getDokumenttypeInfo");
		log.info(String.format("%s har mottat kall om å hente env for dokument med dokumenttypeid=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), dokumenttypeid));
		return dokumentkatalogAdmin.getDokumenttypeInfo(dokumenttypeid, EzbrevAssert.getEnv(env));

	}

	@Operation(summary = "Env", description = "Dette kallet returnerer alle tilgjengelige miljøer.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@GetMapping(value = "/env")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getEnvs"}, percentiles = {0.5, 0.95})
	public List<String> getEnvs() throws EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getEnvs");
	    log.info(String.format("%s returnerer listen over tilgjengelige miljøer: " + Environment.environmentsForDisplay, MDC.get(MDCConstants.MDC_REQUEST_ID)));
		return Environment.environmentsForDisplay;
	}

	@Operation(summary = "Sammenlign", description = "Dette kallet returnerer alle brevmalene som er tilgjengelig for det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "500", description = "Teknisk feil, miljøet finnes ikke", content = @Content )
	})
	@GetMapping(value = "brevmaler/{env}")
	@Cacheable(BREVMALER_CACHENAME)
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevmaler"}, percentiles = {0.5, 0.95})
	public List<InfoFrontend> getBrevmaler(@PathVariable("env") String env) throws EzbrevTechnicalException, EzbrevFunctionalException {

		if (MDC.get(MDCConstants.MDC_REQUEST_ID) == null) {
			MDC.put(MDCConstants.MDC_REQUEST_ID, "getBrevmaler");
		}
		Environment miljo = EzbrevAssert.getEnv(env);
		try {
			log.info(String.format("%s har mottat kall til å hente brevmaler FrontEnd info med env=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env));
			List<DokkatTo> dokumentTypeInfo = Arrays.asList(Objects.requireNonNull(
					restTemplate.getForObject(multiEnvironmentServiceLookup.getDokmetRest(miljo), DokkatTo[].class)));
			ArrayList<InfoFrontend> brevmaler = new ArrayList<>();
			dokumentTypeInfo.stream()
					.filter(x -> x.getDokumentProduksjonsInfo() != null)
					.filter(x -> StringUtils.isNumeric(x.getDokumenttypeId()) || x.getDokumenttypeId().substring(0, 1).equalsIgnoreCase("v"))
					.forEach(x -> {
						InfoFrontend frontend = InfoFrontend.builder()
								.malID(x.getDokumenttypeId())
								.dokumentTittel(x.getDokumentTittel())
								.isRedigerbar(x.getDokumentProduksjonsInfo().isRedigerbar())
								.redigerbarMalId(x.getDokumentProduksjonsInfo().getRedigerbarMalId())
								.hasVedlegg(x.getDokumentProduksjonsInfo().isVedlegg())
								.brevPakke(x.getDokumentProduksjonsInfo().getMalLogikkFil())
								.brevpakkenavn(getLeadingPart((x.getDokumentProduksjonsInfo().getMalXsdReferanse())))
								.build();
						brevmaler.add(frontend);
					});

			log.info(String.format("%s har hentet brevmaler på env=%s med brevmalId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env,
					brevmaler.stream().map(InfoFrontend::getMalID).collect(Collectors.toList())));
			return brevmaler;

		} catch (RestClientException e) {
			log.warn(String.format("%s Rest client exception", MDC.get(MDCConstants.MDC_REQUEST_ID)), e);
			throw new EzbrevTechnicalException("Rest client exception. Client-side HTTP error. feilmelding=%s", e.getMessage());
		}

	}


	@Operation(summary = "Sammenlign", description = "Dette kallet returnerer brevpakkeversjonen for den gitte brevpakken i det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Teknisk feil, miljø eller brevpakke finnes ikke", content = @Content )
	})
	@GetMapping(value = "/brevpakkeversjon/{brevpakke}/{env}")
	@ResponseBody
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevpakkeVersion"}, percentiles = {0.5, 0.95})
	public BrevpakkeVersion getBrevpakkeVersion(@PathVariable("brevpakke") String brevpakke,
												@PathVariable("env") String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "getBrevpakkeVersion");
		log.info(String.format("%s har mottat a kall til å hente Brevpakke versjon med brevpakke=%s og env=%s", MDC
				.get(MDCConstants.MDC_REQUEST_ID), brevpakke, env));
		Environment miljo = EzbrevAssert.getEnv(env);
		String brevpakkeNavn = getBrevpakkeNavn(brevpakke, env);
		log.info("{} sender request til VERA: {}", MDC.get(MDCConstants.MDC_REQUEST_ID), String.format(VERA_VERSION_URL, brevpakkeNavn, env));
		try {
			List<BrevpakkeVersion> versions = Arrays.asList(Objects.requireNonNull(
					restTemplate.getForObject(String.format(VERA_VERSION_URL, brevpakkeNavn, env), BrevpakkeVersion[].class)));
			Assert.isTrue(versions.size() == 1, "Fant ikke brevpakkeversjon");
			this.veraFailed.put(miljo, false);
			return BrevpakkeVersion.builder().version(versions.get(0).getVersion()).build();
		} catch (HttpClientErrorException e) {
			this.veraFailed.put(miljo, true);
			log.error("{} request to vera/brevpakkeversjon failed: returning shim version \"latest\"", MDC.get(MDCConstants.MDC_REQUEST_ID), e);
			return BrevpakkeVersion.builder().version("latest").build();
		}
	}

	public void lastVeraStatusForEnv(Environment environment) throws EzbrevFunctionalException {
		if (this.veraFailed.getOrDefault(environment, false)) {
			throw new EzbrevFunctionalException("previous call to Vera failed");
		}
	}

	private String getBrevpakkeNavn(String brevpakke, String env) throws EzbrevTechnicalException, EzbrevFunctionalException {

		for (InfoFrontend brevmal : getBrevmaler(env)) {
			if (brevmal.getBrevPakke().equals(brevpakke)) {
				return brevmal.getBrevpakkenavn();
			}
		}
		return null;
	}

	private String getLeadingPart(String text) {
		if (!text.contains("/"))
			return text;
		return text.substring(0, text.indexOf('/') > -1 ? text.indexOf('/') : 0);
	}
}