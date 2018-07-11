package no.nav.ezbrev.selftest;

import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodV2Client;
import no.nav.ezbrev.consumer.metaforce.MetawriteClient;
import no.nav.ezbrev.controller.EnvController;
import no.nav.ezbrev.selftest.support.AbstractSelftest;
import no.nav.ezbrev.selftest.support.SelftestResponse;
import no.nav.ezbrev.selftest.test.EzbrevDsSelfTest;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Controller for selftest
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@RestController
@RequestMapping("/internal")
public class SelftestController {

	// Application is up and running
	public static final String APPLICATION_UP = "application: UP";
	// Application is up but refusing connections
	public static final String APPLICATION_DOWN = "application: DOWN";

	/*
	@Value("${applicationName}")
	private String applicationName;
	@Value("${applicationVersion}")
	private String applicationVersion;
*/
	@Inject
	private EzbrevDsSelfTest ezbrevDsSelfTest;

	@Inject
	private DokprodV2Client dokprodV2Client;

	/*
	@Inject
	private DokkatV2Client dokkatV2Client;
	*/
	@Inject
	private MetawriteClient metawriteClient;

	/*
	@Inject
	private DokumentproduksjoninfoClient dokumentproduksjoninfoClient;

	@Inject
	private JoarkSqlService joarkSqlService;

	@Inject
	private DokprodSqlService dokprodSqlService;
	*/

	@Inject
	private EnvController envController;

	@Inject
	private FasitConsumer fasitConsumer;

	@Inject
	private HentDokumentConsumer hentDokumentConsumer;

	/**
	 * Rest JSON view
	 */
	@ResponseBody
	@RequestMapping(value = "/selftest", produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest(HttpServletResponse httpServletResponse) {
		SelftestResponse response = performSelftest();
		if (response.isError()) {
			httpServletResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
		return response;
	}

	/**
	 * Rest JSON view
	 */
	@ResponseBody
	@RequestMapping(value = "/selftest/{env}", produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest(HttpServletResponse httpServletResponse, @PathVariable("env") String env) {
		SelftestResponse response = performSelftest(env);
		if (response.isError()) {
			httpServletResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
		return response;
	}

	/**
	 * Rest JSON view
	 */
	@ResponseBody
	@RequestMapping(value = "/isAlive", produces = MediaType.TEXT_PLAIN_VALUE)
	public String isAlive() {
		return APPLICATION_UP;
	}

	private SelftestResponse performSelftest() {
		return performSelftest(null);
	}

	private SelftestResponse performSelftest(String env) {
		SelftestResponse response = new SelftestResponse();
		//response.setApplication(applicationName);
		//response.setVersion(applicationVersion);
		response.setNode(getServerAddress());

		if (env != null) {
			addEnvSpecific(response, env);
		}
		response.addCheck(new AbstractSelftest("Vera", "list dokkat envs") {
			@Override
			protected void doCheck() throws Exception {
				envController.getEnvs();
			}
		}.check());
		response.addCheck(ezbrevDsSelfTest.check());

		return response;
	}

	private void addEnvSpecific(SelftestResponse response, final String env) {
		response.addCheck(new AbstractSelftest("dokprod Dokumentproduksjon_v2", env) {
			@Override
			protected void doCheck() throws Exception {
				dokprodV2Client.getClient(env).ping();
			}
		}.check());
		response.addCheck(new AbstractSelftest("dokkat V4", env){
			@Override
			protected void doCheck() throws Exception {
				fasitConsumer.getDokkatRest(env, DokkatVersion.V4);
				envController.getEnvs();
			}
		}.check());
		/*
		if (dokkatV1Client.isActive(env)) {
			response.addCheck(new AbstractSelftest("dokkat DokumentkatalogInfo_v1", env) {
				@Override
				protected void doCheck() throws Exception {
					dokkatV1Client.getClient(env).ping();
				}
			}.check());
		} else {
			response.addCheck(new AbstractSelftest("dokkat DokumentkatalogInfo_v2", env) {
				@Override
				protected void doCheck() throws Exception {
					dokkatV2Client.getClient(env).ping();
				}
			}.check());
		}
		*/
		response.addCheck(new AbstractSelftest("dokkat DokumentkatalogAdmin", env) {
			@Override
			protected void doCheck() throws Exception {
				envController.getBrevmaler(env);
			}
		}.check());
		response.addCheck(new AbstractSelftest("metaforce IMetaWriteService", env) {
			@Override
			protected void doCheck() throws Exception {
				metawriteClient.getClient(env).mwGetInfoAndFonts("Arena");
			}
		}.check());


		response.addCheck(new AbstractSelftest("Journal, joark", env) {
			@Override
			protected void doCheck() throws Exception {
				hentDokumentConsumer.getjournalV2(env);
				//dokumentproduksjoninfoClient.getClient(env).ping();
			}
		}.check());
		/*
		response.addCheck(new AbstractSelftest("joark oracle database", env) {
			@Override
			protected void doCheck() throws Exception {
				joarkSqlService.ping(env);
			}
		}.check());
		response.addCheck(new AbstractSelftest("dokprod oracle database", env) {
			@Override
			protected void doCheck() throws Exception {
				dokprodSqlService.ping(env);
			}
		}.check());*/
	}

	private String getServerAddress() {
		try {
			return InetAddress.getLocalHost().getCanonicalHostName();
		} catch (UnknownHostException e) {
			return "N/A";
		}
	}
}
