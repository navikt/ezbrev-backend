package no.nav.ezbrev;

import no.nav.ezbrev.controller.XMLConverterController;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest(classes = {Application.class, TestConfig.class}, webEnvironment = RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("itest")
public class ConvertXmlITest {

	private static final String KONVERTER_XML_URI = "/rest/xmlconverter/convert";

	@Autowired
	public WebTestClient webTestClient;

	@Test
	void skalKonvertereXml() throws IOException {
		var request = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/convertXml/gyldigeDataIXmlKonvertering.json")), UTF_8);

		webTestClient.post()
				.uri(KONVERTER_XML_URI)
				.contentType(APPLICATION_JSON)
				.bodyValue(request)
				.exchange()
				.expectStatus().isOk()
				.expectBody(XMLConverterController.Xml.class);
	}

	@Test
	void skalIkkeKonvertereXmlMedTomBody() throws IOException {
		var request = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/convertXml/ugyldigeDataMedTomBody.json")), UTF_8);

		webTestClient.post()
				.uri(KONVERTER_XML_URI)
				.contentType(APPLICATION_JSON)
				.bodyValue(request)
				.exchange()
				.expectStatus().isBadRequest();
	}

	@Test
	void skalIkkeKonvertereXmlMedDTD() throws IOException {
		var request = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/convertXml/ugyldigeDataIXxeForsoek.json")), UTF_8);

		webTestClient.post()
				.uri(KONVERTER_XML_URI)
				.contentType(APPLICATION_JSON)
				.bodyValue(request)
				.exchange()
				.expectStatus().isBadRequest();
	}
}
