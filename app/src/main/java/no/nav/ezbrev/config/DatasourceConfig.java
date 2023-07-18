package no.nav.ezbrev.config;

public record DatasourceConfig(
		String jdbcUrl,
		String username,
		String password
) {
}
