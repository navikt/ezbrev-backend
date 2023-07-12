package no.nav.ezbrev.config;

import no.nav.ezbrev.repository.BrevdataHistorikkRepository;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import oracle.net.ns.SQLnetDef;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Properties;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@EntityScan(basePackages = {
		"no.nav.ezbrev.domain.kode",
		"no.nav.ezbrev.domain.objects"
})
@EnableJpaRepositories(basePackageClasses = {
		BrevdataRepository.class,
		FilinfoRepository.class,
		DokumentVariantRepository.class,
		DokumentmalRepository.class,
		DokumentVariantRepository.class,
		BrevpakkeRepository.class,
		MaskRepository.class,
		BrevdataHistorikkRepository.class
})
@EnableTransactionManagement
@EnableConfigurationProperties(DataSourceProperties.class)
@Configuration
public class RepositoryConfig {
	@Bean
	@Primary
	DataSource dataSource(final DataSourceProperties dataSourceProperties) throws SQLException {
		PoolDataSource poolDataSource = PoolDataSourceFactory.getPoolDataSource();
		poolDataSource.setURL(dataSourceProperties.getUrl());
		poolDataSource.setUser(dataSourceProperties.getUsername());
		poolDataSource.setPassword(dataSourceProperties.getPassword());
		poolDataSource.setConnectionFactoryClassName(dataSourceProperties.getDriverClassName());

		Properties connProperties = new Properties();
		connProperties.setProperty(SQLnetDef.TCP_CONNTIMEOUT_STR, "3000");
		connProperties.setProperty("oracle.jdbc.thinForceDNSLoadBalancing", "true");
		poolDataSource.setInitialPoolSize(5);
		poolDataSource.setMinPoolSize(2);
		poolDataSource.setMaxPoolSize(10);
		poolDataSource.setMaxConnectionReuseTime(300); // 5min
		poolDataSource.setMaxConnectionReuseCount(100);
		poolDataSource.setConnectionProperties(connProperties);
		return poolDataSource;
	}

	@Bean(initMethod = "migrate")
	public Flyway flyway(DataSource dataSource) {
		return new Flyway(
				new FluentConfiguration()
						.baselineOnMigrate(true)
						.table("schema_version")
						.outOfOrder(true)
						.validateOnMigrate(false)
						.dataSource(dataSource)
		);
	}
}