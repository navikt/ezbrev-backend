package no.nav.ezbrev.config.rest;

import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.alias.ServiceuserTAlias;
import no.nav.ezbrev.consumer.multienv.Environment;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class RestTemplateConfig {

	public static final Duration DURATION = Duration.ofMillis(30000L);


	@Bean
	public RestTemplate restTemplate_q(RestTemplateBuilder restTemplateBuilder, final ServiceuserAlias serviceuserAlias) {
		return restTemplateBuilder
				.interceptors(new CallIdInterceptor())
				.setReadTimeout(DURATION)
				.setConnectTimeout(DURATION)
				.basicAuthentication(serviceuserAlias.getUsername(), serviceuserAlias.getPassword())
				.build();
	}

	@Bean
	public RestTemplate restTemplate_t(RestTemplateBuilder restTemplateBuilder, final ServiceuserTAlias serviceuserTAlias) {
		return restTemplateBuilder
				.interceptors(new CallIdInterceptor())
				.setReadTimeout(DURATION)
				.setConnectTimeout(DURATION)
				.basicAuthentication(serviceuserTAlias.getUsername(), serviceuserTAlias.getPassword())
				.build();
	}

	@Bean
	public Map<String, RestTemplate> restTemplateMap(RestTemplate restTemplate_t, RestTemplate restTemplate_q) {
		Map<String, RestTemplate> map = new HashMap<>();
		map.put(Environment.T0.getEnvClass(), restTemplate_t);
		map.put(Environment.Q0.getEnvClass(), restTemplate_q);
		return map;
	}


}
