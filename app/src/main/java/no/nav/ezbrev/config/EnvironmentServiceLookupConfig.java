package no.nav.ezbrev.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

// Merk: dette må settes opp med rot-prefix = tom streng for at spring skal klare å fylle verdiene inn i et map
@ConfigurationProperties("")
public record EnvironmentServiceLookupConfig(Map<String, EnvironmentConfig> environments) {
}

