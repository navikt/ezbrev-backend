package no.nav.ezbrev;

import no.nav.ezbrev.consumer.dokmet.DokumenttypeinfoConsumer;
import no.nav.ezbrev.domain.to.DokumenttypeInfoToInternal;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static no.nav.ezbrev.consumer.multienv.Environment.Q1;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest(classes = {Application.class, TestConfig.class}, webEnvironment = RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("itest")
public class BestillBrevITest {

	@Autowired
	public WebTestClient webTestClient;

	@MockitoBean
	DokumenttypeinfoConsumer dokumenttypeinfoConsumer;

	@BeforeEach
	void setUp() throws EzbrevFunctionalException, EzbrevTechnicalException {
		DokumenttypeInfoToInternal dok = new DokumenttypeInfoToInternal();
		dok.setRedigerbarMalId("123");
		when(dokumenttypeinfoConsumer.getDokumenttypeInfo("000089", Q1)).thenReturn(dok);
	}

	@Test
	void skalIkkeBestilleBrevGrunnetManglendeBrevmal() throws IOException {
		String json = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/bestillBrev/ugyldigBrevbestillingUtenBrevmal.json")), UTF_8);

		webTestClient.post()
				.uri(uriBuilder -> uriBuilder
						.path("/rest/bestill/{env}")
						.build("q1"))
				.contentType(APPLICATION_JSON)
				.bodyValue(json)
				.exchange()
				.expectStatus().isBadRequest();
	}

	@Test
	void skalIkkeBestilleBrevGrunnetManglendeXml() throws IOException {
		String json = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/bestillBrev/ugyldigBrevbestillingUtenXml.json")), UTF_8);

		webTestClient.post()
				.uri(uriBuilder -> uriBuilder
						.path("/rest/bestill/{env}")
						.build("q1"))
				.contentType(APPLICATION_JSON)
				.bodyValue(json)
				.exchange()
				.expectStatus().isBadRequest();
	}

	@Test
	void skalIkkeBestilleBrevGrunnetXxeForsoek() throws IOException {
		String json = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/bestillBrev/ugyldigBrevbestillingMedXxeForsoek.json")), UTF_8);

		webTestClient.post()
				.uri(uriBuilder -> uriBuilder
						.path("/rest/bestill/{env}")
						.build("q1"))
				.contentType(APPLICATION_JSON)
				.bodyValue(json)
				.exchange()
				.expectStatus().isBadRequest();
	}

}