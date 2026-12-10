package no.nav.ezbrev;

import no.nav.ezbrev.config.EnvironmentServiceLookupConfig;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.oidc.AzureProperties;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

@EnableConfigurationProperties({
		ServiceuserAlias.class,
		AzureProperties.class,
		EnvironmentServiceLookupConfig.class
})

@Configuration
@EnableAutoConfiguration
@EnableResilientMethods
public class ApplicationConfig {
}
