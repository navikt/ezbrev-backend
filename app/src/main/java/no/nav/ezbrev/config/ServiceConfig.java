package no.nav.ezbrev.config;

import no.nav.ezbrev.Service.GodkjennService;
import no.nav.ezbrev.Service.XMLTransformerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Configuration
public class ServiceConfig {

	@Bean
	public XMLTransformerService xmlTransformerService() {
		return new XMLTransformerService();
	}

	@Bean
	public GodkjennService godkjennService() {return new GodkjennService();}
}
