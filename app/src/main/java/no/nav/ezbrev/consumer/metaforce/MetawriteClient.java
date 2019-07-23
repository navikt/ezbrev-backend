package no.nav.ezbrev.consumer.metaforce;

import no.nav.ezbrev.consumer.AbstractWebserviceClient;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import se.metaforce.services.IMetaWriteService;
import se.metaforce.services.MetaWriteInteractOnlineProcess;

import javax.xml.ws.BindingProvider;
import java.io.IOException;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */

public class MetawriteClient extends AbstractWebserviceClient<IMetaWriteService> {

	private static final String WSDL = "/metawrite.wsdl";

	protected IMetaWriteService createClient(String env) throws IOException {
		MetaWriteInteractOnlineProcess service = new MetaWriteInteractOnlineProcess(new ClassPathResource(WSDL).getURL());
		IMetaWriteService port = service.getMetaWriteServiceBinding();
		((BindingProvider) port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, fasitConsumer.getMetaforceMetawriteUrl(env));

		Client client = ClientProxy.getClient(port);
		client.getInInterceptors().add(new MetaforceErrorInterceptor());
		return port;
	}
}
