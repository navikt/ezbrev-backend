package no.nav.ezbrev.consumer.dokprod;

import no.nav.ezbrev.consumer.AbstractVersionedClient;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.binding.DokumentproduksjonV2;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.binding.DokumentproduksjonV2_Service;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.springframework.core.io.ClassPathResource;

import javax.xml.namespace.QName;
import javax.xml.ws.BindingProvider;
import java.io.IOException;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class DokprodV2Client extends AbstractVersionedClient<DokumentproduksjonV2> {

	private static final String WSDL = "/wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v2/Binding.wsdl";

	protected DokumentproduksjonV2 createClient(String env) throws IOException {
		DokumentproduksjonV2_Service service = new DokumentproduksjonV2_Service(new ClassPathResource(WSDL).getURL(),
				new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v2/Binding", "Dokumentproduksjon_v2"));
		DokumentproduksjonV2 port = service.getDokumentproduksjonV2Port();
		((BindingProvider) port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, getWebservice(env));

		Client client = ClientProxy.getClient(port);
		client.getOutInterceptors().add(new SystemSAMLOutInterceptor());
				//wsSAMLSecurityConfigurer.getWsSAMLSecurityInterceptors());
		return port;
	}

	@Override
	protected DokprodVersion getVersion() {
		return DokprodVersion.V2;
	}

}
