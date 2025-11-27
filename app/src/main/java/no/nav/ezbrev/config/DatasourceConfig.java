package no.nav.ezbrev.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record DatasourceConfig(
		@NotBlank String jdbcUrl,
		@NotBlank String username,
		@NotBlank String password
) {
}
