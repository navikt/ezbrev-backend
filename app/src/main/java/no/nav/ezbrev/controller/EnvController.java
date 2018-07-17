package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.domain.to.*;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

	@GetMapping(value = "/dokumenttypeinfo/{dokumenttypeid}")
	public @ResponseBody
	DokumenttypeInfoTo getDokumenttypeInfo(@PathVariable String dokumenttypeid) throws EzbrevTechnicalException, EzbrevFunctionalException {
		log.info(String.format("Processing request for dokumenttypeid=%s", dokumenttypeid));
		return dokumentkatalogAdmin.getDokumenttypeInfo(dokumenttypeid);
	}

	@GetMapping(value = "/env") public @ResponseBody ArrayList<String> getEnvs() {
		List<AppInfo> appInfoList = Arrays.asList(restTemplate.getForObject(GET_ENVS_URL, AppInfo[].class));
		ArrayList<String> environments = new ArrayList<>();
		appInfoList.forEach(x ->environments.add(x.getEnvironment()));
		return environments;
	}

	@GetMapping(value ="brevmaler/{env}")
	public @ResponseBody List<InfoFrontend> getBrevmaler(@PathVariable("env") String env) {
		List<DokkatTo> dokumentTypeInfo = Arrays.asList(restTemplate.getForObject(fasitConsumer.getDokkatRest(env, DokkatVersion.V4), DokkatTo[].class));
		ArrayList<InfoFrontend> relevantAttributes = new ArrayList<>();
		dokumentTypeInfo.stream().filter(x -> x.getDokumentProduksjonsInfo()!=null).forEach(x-> {
			x.setInfoFrontend();
			relevantAttributes.add(x.getInfoFrontend());
		});
		return relevantAttributes;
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

	/*
	// muligens unødvendig. kall tli ezbrevdatabasen
	@GetMapping(value ="/{brevpakke}/leveranser") public @ResponseBody
	List<String> getLeveranser(@PathVariable("brevpakke") String brevpakke) {
		List<String> leveranser = brevdataRepository.getLeveranser(brevpakke);
		Collections.sort(leveranser, Collections.reverseOrder());
		return leveranser;
	}

	// muligens unødvendig. kall tli ezbrevdatabasen
	@GetMapping(value ="/{brevpakke}/{leveranse}/versjon") public @ResponseBody
	List<String> getVersoner(@PathVariable("brevpakke") String brevpakke, @PathVariable("leveranse") String leveranse) {
		List<String> versoner = brevdataRepository.getVersjoner(brevpakke, leveranse);
		Collections.sort(versoner, Collections.reverseOrder());
		return versoner;
	}
	//muligens unødvendig. se kode under kall tli ezbrevdatabasen
	@GetMapping(value ="/{brevpakke}/{leveranse}/{versjon}/maler") public @ResponseBody
	List<String> getMaler(@PathVariable("brevpakke") String brevpakke, @PathVariable("leveranse") String leveranse, @PathVariable("versjon") String versjon) {
		List<String> maler = brevdataRepository.getMaler(brevpakke, leveranse, versjon);
		Collections.sort(maler, Collections.reverseOrder());
		return maler;
	}*/
}