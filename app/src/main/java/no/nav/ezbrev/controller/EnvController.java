package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.domain.to.*;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;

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
	private RestTemplate restTemplate;

	@Inject
	private FasitConsumer fasitConsumer;

	@Inject
	private CacheManager cacheManager;

	@GetMapping(value = "/dokumenttypeinfo/{dokumenttypeid}")
	public @ResponseBody
	DokumenttypeInfoTo getDokumenttypeInfo(@PathVariable String dokumenttypeid) throws EzbrevTechnicalException, EzbrevFunctionalException {
		log.info(String.format("Processing request for dokumenttypeid=%s", dokumenttypeid));
		return dokumentkatalogAdmin.getDokumenttypeInfo(dokumenttypeid);
	}

	@GetMapping(value = "/env") public @ResponseBody List<String> getEnvs() {
		List<AppInfo> appInfoList = Arrays.asList(restTemplate.getForObject(GET_ENVS_URL, AppInfo[].class));
		//return appInfoList.stream().map(appInfo -> appInfo.toString()).collect(Collectors.toList());
		ArrayList<String> environments = new ArrayList<>();
		appInfoList.forEach(x ->environments.add(x.getEnvironment()));
		return environments;
	}

	@GetMapping(value ="brevmaler/{env}")
	@Cacheable(BREVMALER_CACHENAME)
	public @ResponseBody List<InfoFrontend> getBrevmaler(@PathVariable("env") String env) {
		List<DokkatTo> dokumentTypeInfo = Arrays.asList(restTemplate.getForObject(fasitConsumer.getDokkatRest(env, DokkatVersion.V4), DokkatTo[].class));
		ArrayList<InfoFrontend> brevmaler = new ArrayList<>();
		dokumentTypeInfo.stream().filter(x -> x.getDokumentProduksjonsInfo()!=null).forEach(x-> {
			x.setInfoFrontend();
			brevmaler.add(x.getInfoFrontend());
		});
		log.info("getBrevmaler()");
		return brevmaler;
	}

    @GetMapping(value ="/brevpakkeversjon/{brevpakke}/{env}")
    public @ResponseBody BrevpakkeVersion getBrevpakkeVersion(@PathVariable("brevpakke") String brevpakke, @PathVariable("env") String env) {
        String brevpakkeNavn = getBrevpakkeNavn(brevpakke, env);
        List<BrevpakkeVersion> versions = Arrays.asList(restTemplate.getForObject(String.format(VERA_VERSION_URL,brevpakkeNavn,env), BrevpakkeVersion[].class));
        Assert.isTrue(versions.size() == 1, "Fant ikke brevpakkeversjon");
        return BrevpakkeVersion.builder().version(versions.get(0).getVersion()).build();
    }

    private String getBrevpakkeNavn (String brevpakke, String env){
	    for (InfoFrontend brevmal : getBrevmaler(env)) if(brevmal.getBrevPakke().equals(brevpakke)) return brevmal.getBrevpakkenavn();
	    return null;
    }
}