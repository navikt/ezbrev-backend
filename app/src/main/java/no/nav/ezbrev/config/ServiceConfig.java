package no.nav.ezbrev.config;

import no.nav.ezbrev.consumer.dokprod.DokprodV3Client;
import no.nav.ezbrev.consumer.metaforce.MetawriteClient;
import no.nav.ezbrev.service.XMLTransformerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

	@Bean
	public XMLTransformerService xmlTransformerService() {
		return new XMLTransformerService();
	}

	@Bean
	public DokprodV3Client dokprodV3Client() {
		return new DokprodV3Client();
	}

	@Bean
	public MetawriteClient metawriteClient() {
		return new MetawriteClient();
	}

}
