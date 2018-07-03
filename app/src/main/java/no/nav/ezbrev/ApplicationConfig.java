package no.nav.ezbrev;

import io.micrometer.core.instrument.MeterRegistry;
import no.nav.ezbrev.config.alias.DokprodV2Alias;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.metrics.DokTimedAspect;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@EnableConfigurationProperties(value = {
		ServiceuserAlias.class,
		DokprodV2Alias.class,
		NavAppCertAlias.class
})

@Configuration
public class ApplicationConfig {
	@Bean
	public DokTimedAspect timedAspect(MeterRegistry meterRegistry) {
		return new DokTimedAspect(meterRegistry);
	}
}

