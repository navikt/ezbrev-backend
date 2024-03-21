package no.nav.ezbrev.config;

import no.nav.ezbrev.selftest.test.EzbrevDsSelfTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SelftestConfig {

	@Bean
	public EzbrevDsSelfTest ezbrevDsSelfTest() {
		return new EzbrevDsSelfTest();
	}
}
