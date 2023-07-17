package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.tjeneste.virksomhet.journal.v2.binding.JournalV2;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;

@Component
public class JournalV2Config {

	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;
	private final ServiceuserAlias serviceuserAlias;

	private final JournalV2Timouts timeouts;

	private final NavAppCertAlias navAppCertAlias;
	private final STSConfig stsConfig;

	public JournalV2Config(MultiEnvironmentServiceLookup multiEnvironmentServiceLookup, ServiceuserAlias serviceuserAlias, JournalV2Timouts timeouts, NavAppCertAlias navAppCertAlias, STSConfig stsConfig) {
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
		this.serviceuserAlias = serviceuserAlias;
		this.timeouts = timeouts;
		this.navAppCertAlias = navAppCertAlias;
		this.stsConfig = stsConfig;
	}

	public JournalV2 getJournalV2(Environment env) {

		String endpointUrl = multiEnvironmentServiceLookup.getJournalV2Uri(env);

		navAppCertAlias.postConstruct();
		JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();

		clientFactory.setServiceClass(JournalV2.class);
		clientFactory.setAddress(endpointUrl);
		clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));
		clientFactory.setOutInterceptors(Arrays.asList(
				new CxfTimeoutOutInterceptor(timeouts.getDefaultReceiveTimeoutms(), timeouts.getOperationsTimeouts())));
		JournalV2 journalV2 = (JournalV2) (clientFactory.create());
		stsConfig.configureSTS(journalV2);
		return journalV2;


	}
}