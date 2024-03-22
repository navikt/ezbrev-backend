package no.nav.ezbrev.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokmet.DokumenttypeinfoConsumer;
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
import org.slf4j.MDC;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

import static java.lang.String.format;
import static java.util.Arrays.asList;
import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;
import static no.nav.ezbrev.config.mdc.MDCConstants.MDC_REQUEST_ID;
import static org.apache.commons.lang3.StringUtils.isNumeric;

@Slf4j
@RestController
@RequestMapping("rest")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class EnvController {

	private static final String VERA_VERSION_URL = "https://vera.intern.nav.no/api/v1/deploylog?onlyLatest=true&filterUndeployed=true&application=%s&environment=%s";

	private final DokumenttypeinfoConsumer dokumentkatalogAdmin;
	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;
	private final RestTemplate restTemplate;

	private final EnumMap<Environment, Boolean> veraFailed = new EnumMap<>(Environment.class);

	public EnvController(DokumenttypeinfoConsumer dokumentkatalogAdmin,
						 MultiEnvironmentServiceLookup multiEnvironmentServiceLookup,
						 RestTemplate restTemplate) {
		this.dokumentkatalogAdmin = dokumentkatalogAdmin;
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
		this.restTemplate = restTemplate;
	}

	@GetMapping(value = "/dokumenttypeinfo/{dokumenttypeid}/{env}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getDokumenttypeInfo"}, percentiles = {0.5, 0.95})
	public DokumenttypeInfoToInternal getDokumenttypeInfo(@PathVariable String dokumenttypeid,
														  @PathVariable String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		MDC.put(MDC_REQUEST_ID, "getDokumenttypeInfo");
		log.info("{} har mottatt kall om å hente env for dokument med dokumenttypeid={}", MDC.get(MDC_REQUEST_ID), dokumenttypeid);

		return dokumentkatalogAdmin.getDokumenttypeInfo(dokumenttypeid, EzbrevAssert.getEnv(env));
	}

	@Operation(summary = "Env", description = "Dette kallet returnerer alle tilgjengelige miljøer.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "500", description = "Teknisk feil", content = @Content )
	})
	@GetMapping(value = "/env")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getEnvs"}, percentiles = {0.5, 0.95})
	public List<String> getEnvs() {
		MDC.put(MDC_REQUEST_ID, "getEnvs");
	    log.info("{} har mottatt kall om tilgjengelige miljøer={}", MDC.get(MDC_REQUEST_ID), Environment.environmentsForDisplay);

		return Environment.environmentsForDisplay;
	}

	@Operation(summary = "Sammenlign", description = "Dette kallet returnerer alle brevmalene som er tilgjengelig for det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "500", description = "Teknisk feil, miljøet finnes ikke", content = @Content )
	})
	@GetMapping(value = "brevmaler/{env}")
	@Cacheable(BREVMALER_CACHENAME)
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevmaler"}, percentiles = {0.5, 0.95})
	public List<InfoFrontend> getBrevmaler(@PathVariable("env") String env) throws EzbrevTechnicalException, EzbrevFunctionalException {

		if (MDC.get(MDC_REQUEST_ID) == null) {
			MDC.put(MDC_REQUEST_ID, "getBrevmaler");
		}
		Environment miljo = EzbrevAssert.getEnv(env);
		try {
			log.info("{} har mottatt kall om henting av brevmaler i env={}", MDC.get(MDC_REQUEST_ID), env);
			List<DokkatTo> dokumentTypeInfo = asList(Objects.requireNonNull(restTemplate.getForObject(multiEnvironmentServiceLookup.getDokmetRest(miljo), DokkatTo[].class)));

			ArrayList<InfoFrontend> brevmaler = new ArrayList<>();
			dokumentTypeInfo.stream()
					.filter(x -> x.getDokumentProduksjonsInfo() != null)
					.filter(x -> isNumeric(x.getDokumenttypeId()) || x.getDokumenttypeId().substring(0, 1).equalsIgnoreCase("v"))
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

			log.info("{} har hentet brevmaler i env={} med brevmalId={}", MDC.get(MDC_REQUEST_ID), env, brevmaler.stream().map(InfoFrontend::getMalID).toList());

			return brevmaler;
		} catch (RestClientException e) {
			log.warn("{} har fått exception med melding={}", MDC.get(MDC_REQUEST_ID), e.getMessage(), e);
			throw new EzbrevTechnicalException(format("Rest client exception. Client-side HTTP error med feilmelding=%s", e.getMessage()));
		}
	}

	@Operation(summary = "Sammenlign", description = "Dette kallet returnerer brevpakkeversjonen for den gitte brevpakken i det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "400", description = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Teknisk feil, miljø eller brevpakke finnes ikke", content = @Content )
	})
	@GetMapping(value = "/brevpakkeversjon/{brevpakke}/{env}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getBrevpakkeVersion"}, percentiles = {0.5, 0.95})
	public BrevpakkeVersion getBrevpakkeVersion(@PathVariable("brevpakke") String brevpakke,
												@PathVariable("env") String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		MDC.put(MDC_REQUEST_ID, "getBrevpakkeVersion");
		log.info("{} har mottatt kall om å hente Brevpakke-versjon med brevpakke={} og env={}", MDC.get(MDC_REQUEST_ID), brevpakke, env);

		Environment miljo = EzbrevAssert.getEnv(env);
		String brevpakkeNavn = getBrevpakkeNavn(brevpakke, env);
		log.info("{} sender request til VERA: {}", MDC.get(MDC_REQUEST_ID), format(VERA_VERSION_URL, brevpakkeNavn, env));

		try {
			List<BrevpakkeVersion> versions = asList(Objects.requireNonNull(restTemplate.getForObject(format(VERA_VERSION_URL, brevpakkeNavn, env), BrevpakkeVersion[].class)));
			Assert.isTrue(versions.size() == 1, "Fant ikke brevpakkeversjon");
			veraFailed.put(miljo, false);

			return BrevpakkeVersion.builder().version(versions.get(0).getVersion()).build();
		} catch (HttpClientErrorException e) {
			veraFailed.put(miljo, true);
			log.error("{} request to vera/brevpakkeversjon failed: returning shim version \"latest\"", MDC.get(MDC_REQUEST_ID), e);
			return BrevpakkeVersion.builder().version("latest").build();
		}
	}

	public void lastVeraStatusForEnv(Environment environment) throws EzbrevFunctionalException {
		if (veraFailed.getOrDefault(environment, false)) {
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