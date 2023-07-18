package no.nav.ezbrev.selftest;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.cxf.JournalV2Config;
import no.nav.ezbrev.consumer.dokprod.DokprodV3Client;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.consumer.metaforce.MetawriteClient;
import no.nav.ezbrev.controller.EnvController;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.selftest.support.AbstractSelftest;
import no.nav.ezbrev.selftest.support.SelftestResponse;
import no.nav.ezbrev.selftest.test.EzbrevDsSelfTest;
import no.nav.ezbrev.sql.support.DokprodSqlService;
import no.nav.ezbrev.sql.support.JoarkSqlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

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
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000", "http://10.33.44.222:3000"}, allowCredentials = "true")
public class SelftestController {

	// Application is up and running
	public static final String APPLICATION_UP = "application: UP";
	// Application is up but refusing connections
	public static final String APPLICATION_DOWN = "application: DOWN";

	@Value("${APP_VERSION}")
	private String version;

	private EzbrevDsSelfTest ezbrevDsSelfTest;
	private DokprodV3Client dokprodV3Client;
	private MetawriteClient metawriteClient;
	private JoarkSqlService joarkSqlService;
	private DokprodSqlService dokprodSqlService;
	private EnvController envController;
	private MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;
	private JournalV2Config journalV2Config;


	public SelftestController(EzbrevDsSelfTest ezbrevDsSelfTest, DokprodV3Client dokprodV3Client, MetawriteClient metawriteClient,
							  JoarkSqlService joarkSqlService, DokprodSqlService dokprodSqlService, EnvController envController,
							  MultiEnvironmentServiceLookup multiEnvironmentServiceLookup, JournalV2Config journalV2Config) {
		this.ezbrevDsSelfTest = ezbrevDsSelfTest;
		this.dokprodV3Client = dokprodV3Client;
		this.metawriteClient = metawriteClient;
		this.joarkSqlService = joarkSqlService;
		this.dokprodSqlService = dokprodSqlService;
		this.envController = envController;
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
		this.journalV2Config = journalV2Config;
	}

	/**
	 * Rest JSON view
	 */
	@ResponseBody
	@RequestMapping(value = "/selftest", produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest(HttpServletResponse httpServletResponse) {
		SelftestResponse response = performSelftest();
		if (response.isError()) {
			log.warn(String.format("Server feilet applicationNavn=%s feilmelding=%s. ", response.getApplication(), HttpServletResponse.SC_INTERNAL_SERVER_ERROR));
			httpServletResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
		return response;
	}

	/**
	 * Rest JSON view
	 */
	@ResponseBody
	@RequestMapping(value = "/selftest/{env}", produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest(HttpServletResponse httpServletResponse, @PathVariable("env") String env) throws EzbrevFunctionalException {
		SelftestResponse response = performSelftest(EzbrevAssert.getEnv(env));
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

	private SelftestResponse performSelftest(Environment env) {
		SelftestResponse response = new SelftestResponse();

		response.setApplication("Ezbrev");
		response.setVersion(version);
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

	private void addEnvSpecific(SelftestResponse response, final Environment env) {
		response.addCheck(new AbstractSelftest("dokprod Dokumentproduksjon_v3", env) {
			@Override
			protected void doCheck() {
				dokprodV3Client.getClient(env).ping();
			}
		}.check());
		response.addCheck(new AbstractSelftest("dokmet dokumenttypeinfo", env) {
			@Override
			protected void doCheck() throws Exception {
				multiEnvironmentServiceLookup.getDokmetRest(env);
				envController.getEnvs();
			}
		}.check());

		response.addCheck(new AbstractSelftest("dokmet DokumentkatalogAdmin", env) {
			@Override
			protected void doCheck() throws Exception {
				envController.getBrevmaler(env.name());
			}
		}.check());
		response.addCheck(new AbstractSelftest("metaforce IMetaWriteService", env) {
			@Override
			protected void doCheck() {

				metawriteClient.getClient(env).mwGetInfoAndFonts("Arena");
			}
		}.check());
		response.addCheck(new AbstractSelftest("Journal, joark", env) {
			@Override
			protected void doCheck() {
				journalV2Config.getJournalV2(env);

			}
		}.check());
		response.addCheck(new AbstractSelftest("joark oracle database", env) {
			@Override
			protected void doCheck() {
				joarkSqlService.ping(env);
			}
		}.check());
		response.addCheck(new AbstractSelftest("dokprod oracle database", env) {
			@Override
			protected void doCheck() throws Exception {
				dokprodSqlService.ping(env);
			}
		}.check());
	}

	private String getServerAddress() {
		try {
			return InetAddress.getLocalHost().getCanonicalHostName();
		} catch (UnknownHostException e) {
			return "Feilet til å hente server host address. N/A";
		}
	}
}
