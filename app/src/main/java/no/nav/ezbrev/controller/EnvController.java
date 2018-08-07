package no.nav.ezbrev.controller;

import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.domain.to.AppInfo;
import no.nav.ezbrev.domain.to.BrevpakkeVersion;
import no.nav.ezbrev.domain.to.DokkatTo;
import no.nav.ezbrev.domain.to.DokumenttypeInfoTo;
import no.nav.ezbrev.domain.to.InfoFrontend;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import org.apache.commons.lang.StringUtils;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class EnvController {

	public static final String GET_ENVS_URL = "https://vera.adeo.no/api/v1/deploylog?onlyLatest=true&filterUndeployed=true&application=dokkat";

	private final String VERA_VERSION_URL = "https://vera.adeo.no/api/v1/deploylog?onlyLatest=true&filterUndeployed=true&application=%s&environment=%s";

	@Inject
	private DokumentkatalogAdminRestConsumer dokumentkatalogAdmin;

	@Inject
	private FasitConsumer fasitConsumer;

	@Inject
	private CacheManager cacheManager;

	@Inject
	private Map<String, RestTemplate> restTemplateMap;

	@GetMapping(value = "/dokumenttypeinfo/{dokumenttypeid}/{env}")
	public @ResponseBody
	DokumenttypeInfoTo getDokumenttypeInfo(@PathVariable String dokumenttypeid,
										   @PathVariable String env)
			throws EzbrevTechnicalException, EzbrevFunctionalException {
		log.info(String.format("Processing request for dokumenttypeid=%s", dokumenttypeid));
		return dokumentkatalogAdmin.getDokumenttypeInfo(dokumenttypeid, env);
	}

	@ApiOperation(value = "Env", notes = "Dette kallet returnerer alle tilgjengelige miljøer.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 500, message = "Teknisk feil")
	})
	@GetMapping(value = "/env")
	public @ResponseBody
	List<String> getEnvs()
			throws EzbrevTechnicalException {
		List<AppInfo> appInfoList;
		try {
			appInfoList = Arrays.asList(restTemplateMap.get("restTemplate_q").getForObject(GET_ENVS_URL, AppInfo[].class));
		} catch (RestClientException e) {
			log.warn("Reast Client Exception", e);
			throw new EzbrevTechnicalException("Rest client exception. Client-side HTTP error.");
		}
		return appInfoList.stream().map(appInfo -> appInfo.toString()).collect(Collectors.toList());
	}

	@ApiOperation(value = "Sammenlign", notes = "Dette kallet returnerer alle brevmalene som er tilgjengelig for det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 500, message = "Teknisk feil, miljøet finnes ikke")
	})
	@GetMapping(value = "brevmaler/{env}")
	@Cacheable(BREVMALER_CACHENAME)
	public @ResponseBody
	List<InfoFrontend> getBrevmaler(@PathVariable("env") String env)
			throws EzbrevTechnicalException {
		List<DokkatTo> dokumentTypeInfo;
		try {
			dokumentTypeInfo = Arrays.asList(restTemplateMap.get("restTemplate_" + env.charAt(0))
					.getForObject(fasitConsumer.getDokkatRest(env, DokkatVersion.V4), DokkatTo[].class));
		} catch (RestClientException e) {
			log.warn("Rest client exception", e);
			throw new EzbrevTechnicalException("Rest client exception. Client-side HTTP error.");
		}
		ArrayList<InfoFrontend> brevmaler = new ArrayList<>();
		dokumentTypeInfo.stream()
				.filter(x -> x.getDokumentProduksjonsInfo() != null)
				.filter(x -> StringUtils.isNumeric(x.getDokumenttypeId()) || x.getDokumenttypeId()
						.startsWith("v") || x.getDokumenttypeId().startsWith("V"))
				.forEach(x -> {
					x.setInfoFrontend();
					brevmaler.add(x.getInfoFrontend());
				});
		return brevmaler;
	}

	@ApiOperation(value = "Sammenlign", notes = "Dette kallet returnerer brevpakkeversjonen for den gitte brevpakken i det gitte miljøet.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
			@ApiResponse(code = 500, message = "Teknisk feil, miljø eller brevpakke finnes ikke")
	})
	@GetMapping(value = "/brevpakkeversjon/{brevpakke}/{env}")
	public @ResponseBody
	BrevpakkeVersion getBrevpakkeVersion(@PathVariable("brevpakke") String brevpakke,
										 @PathVariable("env") String env)
			throws EzbrevTechnicalException {
		String brevpakkeNavn = getBrevpakkeNavn(brevpakke, env);
		List<BrevpakkeVersion> versions = Arrays.asList(restTemplateMap.get("restTemplate_" + env.charAt(0))
				.getForObject(String.format(VERA_VERSION_URL, brevpakkeNavn, env), BrevpakkeVersion[].class));
		Assert.isTrue(versions.size() == 1, "Fant ikke brevpakkeversjon");
		return BrevpakkeVersion.builder().version(versions.get(0).getVersion()).build();
	}

	private String getBrevpakkeNavn(String brevpakke, String env) throws EzbrevTechnicalException {
		for (InfoFrontend brevmal : getBrevmaler(env)) {
			if (brevmal.getBrevPakke().equals(brevpakke)) {
				return brevmal.getBrevpakkenavn();
			}
		}
		return null;
	}
}