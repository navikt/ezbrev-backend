package no.nav.ezbrev.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record EnvironmentConfig (
		@NotBlank String dokumenttypeinfoUri,
		@NotBlank String dokumentproduksjonUri,
		@NotBlank String metaforceUri,
		@Valid DatasourceConfig dokprodDS,
		@Valid DatasourceConfig joarkDS,
		@NotBlank String safOauthScope,
		@NotBlank String safUri
) {
}
