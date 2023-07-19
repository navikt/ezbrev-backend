package no.nav.ezbrev;

import io.micrometer.core.instrument.MeterRegistry;
import no.nav.ezbrev.config.EnvironmentServiceLookupConfig;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.alias.ServiceuserTAlias;
import no.nav.ezbrev.monitor.DokMonitoringAspect;
import no.nav.ezbrev.config.oidc.AzureProperties;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.retry.annotation.EnableRetry;

@EnableConfigurationProperties({
		ServiceuserAlias.class,
        ServiceuserTAlias.class,
		NavAppCertAlias.class,
		AzureProperties.class,
		EnvironmentServiceLookupConfig.class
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
