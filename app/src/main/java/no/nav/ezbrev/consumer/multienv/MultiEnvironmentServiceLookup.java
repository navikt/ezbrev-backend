package no.nav.ezbrev.consumer.multienv;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.DatasourceConfig;
import no.nav.ezbrev.config.EnvironmentConfig;
import no.nav.ezbrev.config.EnvironmentServiceLookupConfig;
import org.springframework.stereotype.Component;

import static no.nav.ezbrev.config.oidc.AzureProperties.CLIENT_REGISTRATION_SAF;

@Component
@Slf4j
public class MultiEnvironmentServiceLookup {

	public final EnvironmentServiceLookupConfig environmentServiceLookupConfig;

	public MultiEnvironmentServiceLookup(EnvironmentServiceLookupConfig client) {
		this.environmentServiceLookupConfig = client;
	}

	public DatasourceConfig findDataSourceForEnv(Datasources datasource, Environment env) {
		EnvironmentConfig environment = getEnvironment(env);
		if (environment != null) {
			return switch (datasource) {
				case DOKPROD -> environment.dokprodDS();
				case JOARK -> environment.joarkDS();
			};
		}
		throw new RuntimeException("Not found! datasource=" + datasource + " in env=" + env);
	}

	private EnvironmentConfig getEnvironment(Environment env) {
		return environmentServiceLookupConfig.environments().get(env.name().toLowerCase());
	}

	public String getDokprodWebservice(Environment env) {
		return getEnvironment(env).dokumentproduksjonUri();
	}

	public String getDokmetRest(Environment env) {
		return getEnvironment(env).dokumenttypeinfoUri();
	}

	public String getMetaforceMetawriteUrl(Environment env) {
		return getEnvironment(env).metaforceUri();
	}

	public String getSafUri(Environment environment) {
		return getEnvironment(environment).safUri();
	}

	public static String getRegistrationIdForEnv(Environment env) {
		return getRegistrationIdForEnv(env.name().toLowerCase());
	}

	public static String getRegistrationIdForEnv(String env) {
		return CLIENT_REGISTRATION_SAF + "_" + env;
	}

	public enum Datasources {
		JOARK,
		DOKPROD
	}
}
