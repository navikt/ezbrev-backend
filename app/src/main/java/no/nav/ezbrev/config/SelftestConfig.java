package no.nav.ezbrev.config;

import no.nav.ezbrev.selftest.test.EzbrevDsSelfTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Configuration
public class SelftestConfig {

	@Bean
	public EzbrevDsSelfTest ezbrevDsSelfTest() {
		return new EzbrevDsSelfTest();
	}
}
