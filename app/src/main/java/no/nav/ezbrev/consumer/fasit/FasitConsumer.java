package no.nav.ezbrev.consumer.fasit;

import lombok.extern.slf4j.Slf4j;
import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import org.apache.commons.lang3.StringUtils;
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
	private static final String DOKKAT_POST_URL = ".adeo.no/dokkat/rest/dokumenttypeinfo/";
	private static final String DOKPROD_PRE_URL = "https://dokprod-";
	private static final String DOKPROD_POST_URL = ".nais.preprod.local/dokprod/ws/dokumentproduksjon/";

	public FasitConsumer(FasitClient client) {
		this.client = client;
	}

	public FasitClient.Datasource findDataSourceForEnv(String application, String dataSourceName, String env) {
		FasitClient.Application dokkat = client.getApplication(env, application);
		return dokkat.getDatasource(dataSourceName);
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

	public String getDokkatWebservice(String env, DokkatVersion dokkatVersion) {
		switch (dokkatVersion) {
			case V1:
				return getDokprod(env).getWebservice("DokumentkatalogInfo_v1");
			case V2:

				return getDokprod(env).getWebservice("DokumentkatalogInfo_v2");
			case V4:
				return getDokprod(env).getWebservice("DokumentkatalogInfo_v4");
			default:
				throw new IllegalStateException(IMPOSSIBLE);
		}
	}

	public String getDokkatRest(String env, DokkatVersion dokkatVersion) {
		switch (dokkatVersion) {
			case V2:
				return PRE_URl + env + DOKKAT_POST_URL + "v2";
			case V3:
				return PRE_URl + env + DOKKAT_POST_URL + "v3";
			case V4:
				return PRE_URl + env + DOKKAT_POST_URL + "v4";
			default:
				throw new IllegalStateException(IMPOSSIBLE);
		}
	}

	public String getMetaforceMetawriteUrl(String env) {
		return PRE_URl + env +
				".adeo.no/metaforce/Metaforce.Interact.GS_Webservice/Metaforce.Interact.Webservice.svc/ws2007HttpBindingGeneralService";
	}

	private FasitClient.Application getDokprod(String env) {
		return client.getApplication(env, "dokprod");
	}
}
