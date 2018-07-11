package no.nav.ezbrev.consumer;

import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.ezbrev.service.fasit.to.Credential;
import no.nav.ezbrev.util.Environment;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.inject.Inject;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Service
public class FasitConsumer {

	private static final Logger LOG = LoggerFactory.getLogger(FasitConsumer.class);
	public static final String SRV_USER_EZBREV = "srvezbrev";

	@Inject
	public FasitClient client;

	public FasitClient.Datasource findDataSourceForEnv(String application, String dataSourceName, String env) {
		FasitClient.Application dokkat = client.getApplication(env, application);
		return dokkat.getDatasource(dataSourceName);
	}

	public FasitClient.Credential getCredential(String env) {
		return client.getApplication(env, "ezbrev").getCredential(SRV_USER_EZBREV);
	}

	public Credential getCredentialAndCert(Environment env) {
		String envName = env.toString().toLowerCase() + 1;
		FasitClient.Application ezbrev = client.getApplication(envName, "ezbrev");
		try {
			FasitClient.Credential credential = ezbrev.getCredential(SRV_USER_EZBREV);
			FasitClient.Certificate certificate = ezbrev.getCertificate(SRV_USER_EZBREV);

			return map(credential, certificate, env);
		} catch (Exception e) {
			LOG.warn(String.format("could not obtain credential for env %s:%s", env, e.getMessage()));
			return null;
		}
	}

	public String getDokprodWebservice(String env, DokprodVersion dokprodVersion) {
		switch (dokprodVersion) {
			case V1:
				return getDokprod(env).getWebservice("Dokumentproduksjon_v1");
			case V2:
				return getDokprod(env).getWebservice("Dokumentproduksjon_v2");
			case V3:
				return getDokprod(env).getWebservice("Dokumentproduksjon_v3");
			default:
				throw new IllegalStateException("impossible");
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
				throw new IllegalStateException("impossible");
		}
	}

	public String getDokkatRest(String env, DokkatVersion dokkatVersion) {
		switch (dokkatVersion) {
			case V2:
				return client.getApplication(env, "dokkat").getRestservice("DokumenttypeInfo_v2");
			case V3:
				return client.getApplication(env, "dokkat").getRestservice("DokumenttypeInfo_v3");
			case V4:
				return client.getApplication(env, "dokkat").getRestservice("DokumenttypeInfo_v4");
			default:
				throw new IllegalStateException("impossible");
		}
	}

	public String getMetaforceGeneralserviceUrl(String env) {
		return getDokprod(env).getBaseUrl("metaforceEndpoint");
	}

	public String getMetaforceMetawriteUrl(String env) {
		return getMetaforceBaseUrl(env) +
				"/metaforce/metaforce.Interact.MW_Webservice/metaforce.Interact.Webservice.svc/ws2007HttpBindingMetaWriteService";
	}

	/**
	 * Url used by metawrite client, provides the word plugin with config and the metawriteurl
	 */
	public String getMetaforceMetawriteClientUrl(String env) {
		return getMetaforceBaseUrl(env) +
				"/metaforce/metaforce.Interact.MW_Webservice/metaforce.Interact.Webservice.svc/Ws2007HttpBindingConfigurationService";
	}

	public String getDokumentproduksjonInfoV1Url(String env) {
		return getDokprod(env).getWebservice("DokumentproduksjonInfo_v1");
	}

	public String getDokumentproduksjonInfoV4Url(String env) {
		return getDokprod(env).getWebservice("DokumentproduksjonInfo_v4");
	}

	public String getJoarkJournalUrl(String env) {
		return getJoarkBaseUrl(env) + "/joark/Journal";
	}

	private String getMetaforceBaseUrl(String env) {
		String generalserviceUrl = getMetaforceGeneralserviceUrl(env);
		// example https://app-u1.adeo.no/metaforce/Metaforce.Interact.GS_Webservice/Metaforce.Interact.Webservice.svc/ws2007HttpBindingGeneralService
		return StringUtils.substringBefore(generalserviceUrl, "/metaforce/");
	}

	private String getJoarkBaseUrl(String env) {
		String arkiverDokUrl = getDokprod(env).getWebservice("ArkiverDokumentproduksjon_v1");
		return StringUtils.substringBefore(arkiverDokUrl, "/joark/");
	}

	private FasitClient.Application getDokprod(String env) {
		return client.getApplication(env, "dokprod");
	}

	private Credential map(FasitClient.Credential credential, FasitClient.Certificate certificate, Environment env) {
		return Credential.CredentialBuilder.with()
				.username(credential.getUser())
				.password(credential.getPwd())
				.name(certificate.getName())
				.keystoreAlias(certificate.getKeystorealias())
				.keystorePassword(certificate.getPwd())
				.keystore(certificate.getKeystore())
				.env(env)
				.build();
	}
}
