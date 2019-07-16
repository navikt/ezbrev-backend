package no.nav.ezbrev.config.sts;

import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.alias.ServiceuserTAlias;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Component
public class STSConfig {

	@Value("${security_token_service.url}")
	private String stsUrl;

	@Inject
	private ServiceuserAlias serviceuserAlias;

	@Inject
	private ServiceuserTAlias serviceuserTAlias;

	public void configureSTS(Object port) {
		Client client = ClientProxy.getClient(port);
		STSConfigUtil.configureStsRequestSamlToken(client, stsUrl, serviceuserAlias.getUsername(), serviceuserAlias.getPassword());
	}

}
