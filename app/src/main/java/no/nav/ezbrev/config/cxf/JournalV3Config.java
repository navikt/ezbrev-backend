package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.journal.v3.JournalV3;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.interceptor.LoggingInInterceptor;
import org.apache.cxf.interceptor.LoggingOutInterceptor;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.springframework.stereotype.Component;

import java.util.Collections;


@Component
public class JournalV3Config {

	private static final String ENDPOINTURL = "https://dokarkiv-TEMPLATE_ENV.nais.preprod.local/services/journal/v3";

	private final ServiceuserAlias serviceuserAlias;
	private final NavAppCertAlias navAppCertAlias;
	private final STSConfig stsConfig;

	public JournalV3Config(ServiceuserAlias serviceuserAlias, NavAppCertAlias navAppCertAlias, STSConfig stsConfig) {
		this.serviceuserAlias = serviceuserAlias;
		this.navAppCertAlias = navAppCertAlias;
		this.stsConfig = stsConfig;
	}

	public JournalV3 getJournalV3(String env) {
		String endpointUrl = ENDPOINTURL.replace("TEMPLATE_ENV", env);
		serviceuserAlias.postConstruct();
		navAppCertAlias.postConstruct();
		JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();
		clientFactory.setServiceClass(JournalV3.class);
		clientFactory.setAddress(endpointUrl);
		clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));

		LoggingInInterceptor in = new LoggingInInterceptor();
		in.setPrettyLogging(true);
		clientFactory.getInInterceptors().add(in);

		LoggingOutInterceptor out = new LoggingOutInterceptor();
		out.setPrettyLogging(true);
		clientFactory.getOutInterceptors().add(out);
		clientFactory.getOutInterceptors().add((new SystemSAMLOutInterceptor()));

		JournalV3 journalV3 = (JournalV3) clientFactory.create();


		Client client = ClientProxy.getClient(journalV3);
		setClientTimeout(client);

		return journalV3;
	}


	public void setClientTimeout(Client client) {

		HTTPConduit conduit = (HTTPConduit) client.getConduit();
		HTTPClientPolicy httpClientPolicy = new HTTPClientPolicy();
		httpClientPolicy.setConnectionTimeout(30000L);
		httpClientPolicy.setReceiveTimeout(30000L);
		conduit.setClient(httpClientPolicy);

	}
}
