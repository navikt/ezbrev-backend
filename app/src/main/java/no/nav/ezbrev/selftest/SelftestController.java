package no.nav.ezbrev.selftest;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokprod.DokprodV3Client;
import no.nav.ezbrev.consumer.hentdokument.SafHentDokumentConsumer;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.metaforce.MetawriteClient;
import no.nav.ezbrev.controller.EnvController;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.selftest.support.AbstractSelftest;
import no.nav.ezbrev.selftest.support.SelftestResponse;
import no.nav.ezbrev.selftest.test.EzbrevDsSelfTest;
import no.nav.ezbrev.sql.support.DokprodSqlService;
import no.nav.ezbrev.sql.support.JoarkSqlService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
@RequestMapping("/rest/selftest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000", "http://10.33.44.222:3000"}, allowCredentials = "true")
public class SelftestController {

	private final EzbrevDsSelfTest ezbrevDsSelfTest;
	private final DokprodV3Client dokprodV3Client;
	private final MetawriteClient metawriteClient;
	private final JoarkSqlService joarkSqlService;
	private final DokprodSqlService dokprodSqlService;
	private final EnvController envController;
	private final SafHentDokumentConsumer safHentDokumentConsumer;


	public SelftestController(EzbrevDsSelfTest ezbrevDsSelfTest, DokprodV3Client dokprodV3Client, MetawriteClient metawriteClient,
							  JoarkSqlService joarkSqlService, DokprodSqlService dokprodSqlService, EnvController envController,
							  SafHentDokumentConsumer safHentDokumentConsumer ) {
		this.ezbrevDsSelfTest = ezbrevDsSelfTest;
		this.dokprodV3Client = dokprodV3Client;
		this.metawriteClient = metawriteClient;
		this.joarkSqlService = joarkSqlService;
		this.dokprodSqlService = dokprodSqlService;
		this.envController = envController;
		this.safHentDokumentConsumer = safHentDokumentConsumer;
	}

	@ResponseBody
	@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest() {
		SelftestResponse response = performSelftest(null);
		if (response.isError()) {
			log.warn(String.format("Selftest server feilet applicationNavn=%s feilmelding=%s. ", response.getApplication(), HttpServletResponse.SC_INTERNAL_SERVER_ERROR));
		}
		return response;
	}

	@ResponseBody
	@RequestMapping(value = "/{env}", produces = MediaType.APPLICATION_JSON_VALUE)
	public SelftestResponse selftest(@PathVariable("env") String env) throws EzbrevFunctionalException {
		return performSelftest(EzbrevAssert.getEnv(env));
	}


	private SelftestResponse performSelftest(Environment env) {
		SelftestResponse response = new SelftestResponse();

		response.setApplication("Ez Brev");
		response.setVersion("0.0.0");
		response.setNode(getServerAddress());

		if (env != null) {
			addEnvSpecific(response, env);
		}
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
		response.addCheck(new AbstractSelftest("Vera", "vera") {
			@Override
			protected void doCheck() throws Exception {
				envController.lastVeraStatusForEnv(env);
			}
		}.check());
		response.addCheck(new AbstractSelftest("hentDokument, Saf", env) {
			@Override
			protected void doCheck() throws EzbrevFunctionalException {
				safHentDokumentConsumer.lastSafStatusForEnv(env);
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
