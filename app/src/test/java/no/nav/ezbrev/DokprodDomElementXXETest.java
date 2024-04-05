package no.nav.ezbrev;

import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class DokprodDomElementXXETest {

	@Test
	void skalNekteXXEForsoek() throws IOException {

		String xxeForsoek = IOUtils.toString(requireNonNull(this.getClass().getResourceAsStream("/xxeForsoek.xml")), UTF_8);

		assertThatExceptionOfType(IllegalStateException.class)
				.isThrownBy(() -> DokprodConsumer.createDomElement(xxeForsoek))
				.withMessageContaining("DOCTYPE is disallowed when the feature \"http://apache.org/xml/features/disallow-doctype-decl\" set to true.");
	}

}