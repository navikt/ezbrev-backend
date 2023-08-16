package no.nav.ezbrev.consumer.dokprod;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.ezbrev.consumer.AbstractWebserviceClient;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.DokumentproduksjonV3;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.xml.namespace.QName;

@Slf4j
public class DokprodV3Client extends AbstractWebserviceClient<DokumentproduksjonV3> {

	private static final String WSDL = "/wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v3/Binding.wsdl";

	@Autowired
	private STSConfig stsConfig;

	@Autowired
	private Bus bus;

	@Override
	protected DokumentproduksjonV3 createClient(Environment env) throws Exception {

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

	protected String getWebservice(Environment env) {
		MDC.put(MDCConstants.CONSUMER_ID, "getWebservice");
		try {
			log.info("{} har mottatt kall til å hente DOKPROD webservice  med env={}",
					MDC.get(MDCConstants.CONSUMER_ID), env);
			return multiEnvironmentServiceLookup.getDokprodWebservice(env);
		} catch (IllegalStateException e) {
			log.warn("{} Fant ingen webservice for env: {}",
					MDC.get(MDCConstants.CONSUMER_ID), env);
			throw new IllegalStateException(String.format("%s Fant ingen webservice for env:%s",
					MDC.get(MDCConstants.CONSUMER_ID), env));
		}
	}
}
