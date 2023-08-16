package no.nav.ezbrev;

import no.nav.ezbrev.config.sts.STSConfig;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;


public class TestConfig {

	@Bean
	STSConfig stsConfigMock() {
		return Mockito.mock(STSConfig.class);
	}

}
