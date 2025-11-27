package no.nav.ezbrev.config;

import jakarta.validation.Valid;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

// Merk: dette må settes opp med rot-prefix = tom streng for at spring skal klare å fylle verdiene inn i et map
@ConfigurationProperties("")
@Validated
public record EnvironmentServiceLookupConfig(@Valid Map<String, EnvironmentConfig> environments) {
}

