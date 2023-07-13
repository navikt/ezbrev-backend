package no.nav.ezbrev.consumer.fasit;

import lombok.extern.slf4j.Slf4j;
import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import org.springframework.stereotype.Component;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Component
@Slf4j
public class FasitConsumer {

	public final FasitClient client;
	private static final String IMPOSSIBLE = "impossible";
	private static final String PRE_URl = "https://app-";
	private static final String DOKMET_URl = "https://dokmet-%s.dev.intern.nav.no/rest/dokumenttypeinfo/";
	private static final String DOKPROD_PRE_URL = "https://dokprod-";
	private static final String DOKPROD_POST_URL = ".nais.preprod.local/dokprod/ws/dokumentproduksjon/";

	public FasitConsumer(FasitClient client) {
		this.client = client;
	}

	public FasitClient.Datasource findDataSourceForEnv(String application, String dataSourceName, String env) {
		return client.getApplication(env, application).getDatasource(dataSourceName);
	}

	public String getDokprodWebservice(String env, DokprodVersion dokprodVersion) {
		switch (dokprodVersion) {
			case V1:
				return DOKPROD_PRE_URL + env + DOKPROD_POST_URL + "v1";
			case V2:
				return DOKPROD_PRE_URL + env + DOKPROD_POST_URL + "v2";
			case V3:
				return DOKPROD_PRE_URL + env + DOKPROD_POST_URL + "v3";
			default:
				throw new IllegalStateException(IMPOSSIBLE);
		}
	}

	public String getDokmetRest(String env) {
		return DOKMET_URl.formatted(env);
	}

	public String getMetaforceMetawriteUrl(String env) {
		return PRE_URl + env +
				".adeo.no/metaforce/Metaforce.Interact.GS_Webservice/Metaforce.Interact.Webservice.svc/ws2007HttpBindingGeneralService";
	}
}
