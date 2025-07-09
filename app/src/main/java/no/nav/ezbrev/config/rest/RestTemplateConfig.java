package no.nav.ezbrev.config.rest;

import no.nav.ezbrev.config.alias.ServiceuserAlias;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

	public static final Duration DURATION = Duration.ofSeconds(30);

	@Bean
	public RestTemplate restTemplate_q(RestTemplateBuilder restTemplateBuilder, final ServiceuserAlias serviceuserAlias) {
		return restTemplateBuilder
				.interceptors(new CallIdInterceptor())
				.readTimeout(DURATION)
				.connectTimeout(DURATION)
				.basicAuthentication(serviceuserAlias.getUsername(), serviceuserAlias.getPassword())
				.build();
	}
}
