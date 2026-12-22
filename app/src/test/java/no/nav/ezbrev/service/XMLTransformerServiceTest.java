package no.nav.ezbrev.service;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static no.nav.ezbrev.service.XMLTransformerService.transformXML;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class XMLTransformerServiceTest {

	@Test
	void skalAvviseDoctype() {
		assertThatExceptionOfType(IllegalArgumentException.class)
				.isThrownBy(() -> transformXML("<!DOCTYPE brev><brev/>"))
				.withMessage("DOCTYPE is not allowed");
	}

	@Test
	void skalNekteXXEForsoek() throws IOException {

		String xxeForsoek = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/xxeForsoek.xml")), UTF_8);

		assertThatExceptionOfType(RuntimeException.class)
				.isThrownBy(() -> transformXML(xxeForsoek))
				.withMessage("DOCTYPE is not allowed");
	}
}