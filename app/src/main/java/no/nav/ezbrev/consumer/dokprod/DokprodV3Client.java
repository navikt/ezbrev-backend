package no.nav.ezbrev.consumer.dokprod;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.ezbrev.consumer.AbstractWebserviceClient;
import no.nav.ezbrev.consumer.VersionedClient;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.DokumentproduksjonV3;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.slf4j.MDC;

import javax.inject.Inject;
import javax.xml.namespace.QName;
import java.util.concurrent.TimeUnit;

@Slf4j
public class DokprodV3Client extends AbstractWebserviceClient<DokumentproduksjonV3> implements VersionedClient {

	private static final String WSDL = "/wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v3/Binding.wsdl";

	@Inject
	private STSConfig stsConfig;

	@Inject
	private Bus bus;
	private LoadingCache<String, Boolean> isActiveCache = CacheBuilder.newBuilder()
			.expireAfterWrite(TIMEOUT_MINUTES, TimeUnit.MINUTES)
			.build(new CacheLoader<String, Boolean>() {
				@Override
				public Boolean load(String env) throws Exception {
					return isActive0(env);
				}
			});

	@Override
	protected DokumentproduksjonV3 createClient(String env) throws Exception {

		JaxWsProxyFactoryBean factoryBean = new JaxWsProxyFactoryBean();
		factoryBean.setBus(bus);
		factoryBean.setEndpointName(new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v3/Binding", "Dokumentproduksjon_v3Port"));
		factoryBean.setServiceName(new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v3/Binding", "Dokumentproduksjon_v3"));
		factoryBean.setWsdlLocation(new org.springframework.core.io.ClassPathResource(WSDL).getURL().toString());
		factoryBean.setAddress(getWebservice(env));
		factoryBean.getFeatures().add(new WSAddressingFeature());
		DokumentproduksjonV3 port = factoryBean.create(DokumentproduksjonV3.class);

		stsConfig.configureSTS(port);
		return port;
	}

	public boolean isActive(String env) {
		return isActiveCache.getUnchecked(env);
	}

	private boolean isActive0(String env) {
		try {
			getWebservice(env);
		} catch (IllegalArgumentException e) {
			// not the prettiest api, we cache locally as the api does not cache pdfErrorCount
			if (!e.getMessage().contains("Not found")) {
				throw e;
			}
			return false;
		}
		return true;
	}

	protected String getWebservice(String env) {
		MDC.put(MDCConstants.CONSUMER_ID, "getWebservice");
		try {
			log.info("{} har moattt kall til å hente DOKPROD webservice  med env={}",
					MDC.get(MDCConstants.CONSUMER_ID), env);
			return fasitConsumer.getDokprodWebservice(env);
		} catch (IllegalStateException e) {
			log.warn("{} Fant ingen webservise for env: {}",
					MDC.get(MDCConstants.CONSUMER_ID), env);
			throw new IllegalStateException(String.format("%s Fant ingen webservise for env:%s",
					MDC.get(MDCConstants.CONSUMER_ID), env));
		}
	}
}
