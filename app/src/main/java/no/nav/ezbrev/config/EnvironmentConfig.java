package no.nav.ezbrev.config;

public record EnvironmentConfig (
		String dokumenttypeinfoUri,
		String dokumentproduksjonUri,
		String metaforceUri,
		DatasourceConfig dokprodDS,
		DatasourceConfig joarkDS,
		String safOauthScope,
		String safUri
) {
}
