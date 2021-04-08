package no.nav.ezbrev;

import io.micrometer.core.instrument.MeterRegistry;
import no.nav.ezbrev.config.alias.DokprodV2Alias;
import no.nav.ezbrev.config.alias.FasitProperties;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.alias.ServiceuserTAlias;
import no.nav.ezbrev.monitor.DokMonitoringAspect;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.retry.annotation.EnableRetry;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@EnableConfigurationProperties({
		ServiceuserAlias.class,
        ServiceuserTAlias.class,
		DokprodV2Alias.class,
		NavAppCertAlias.class,
		FasitProperties.class
})

@Configuration
@EnableAutoConfiguration
@EnableAspectJAutoProxy
@EnableRetry
public class ApplicationConfig {
	@Bean
	public DokMonitoringAspect timedAspect(MeterRegistry meterRegistry) {
		return new DokMonitoringAspect(meterRegistry);
	}
}
