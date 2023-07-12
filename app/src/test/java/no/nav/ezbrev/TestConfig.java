package no.nav.ezbrev;

import no.nav.ezbrev.config.sts.STSConfig;
// import no.nav.freg.security.test.oidc.tools.RsaKey;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;


public class TestConfig {

	@Bean
	STSConfig stsConfigMock() {
		return Mockito.mock(STSConfig.class);
	}

	// @Bean
	// List<RsaKey> keys() {
	// 	return Collections.emptyList();
	// }
}
