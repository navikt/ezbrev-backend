package no.nav.ezbrev.consumer.metaforce;

import jakarta.xml.ws.BindingProvider;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.AbstractWebserviceClient;
import no.nav.ezbrev.consumer.multienv.Environment;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.slf4j.MDC;
import org.springframework.core.io.ClassPathResource;
import se.metaforce.services.IMetaWriteService;
import se.metaforce.services.MetaWriteInteractOnlineProcess;

import java.io.IOException;

@Slf4j
public class MetawriteClient extends AbstractWebserviceClient<IMetaWriteService> {

	private static final String WSDL = "/metawrite.wsdl";

	protected IMetaWriteService createClient(Environment env) throws IOException {
		MDC.put(MDCConstants.CONSUMER_ID, "createClient");
		MetaWriteInteractOnlineProcess service = new MetaWriteInteractOnlineProcess(new ClassPathResource(WSDL).getURL());
		IMetaWriteService port = service.getMetaWriteServiceBinding();
		((BindingProvider) port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, multiEnvironmentServiceLookup.getMetaforceMetawriteUrl(env));

		Client client = ClientProxy.getClient(port);
		client.getInInterceptors().add(new MetaforceErrorInterceptor());
		log.info(String.format("%s har hentet client port=%s ", MDC.get(MDCConstants.CONSUMER_ID), port));
		return port;
	}
}
