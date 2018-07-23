package no.nav.ezbrev.consumer.dokprod;

import no.nav.ezbrev.config.alias.EngagnsstonadAlias;
import no.nav.ezbrev.consumer.AbstractVersionedClient;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.ezbrev.service.fasit.WebVersion;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.DokumentproduksjonV3;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.binding.DokumentproduksjonV3_Service;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;

import javax.inject.Inject;
import javax.xml.namespace.QName;
import javax.xml.ws.BindingProvider;

/**
 * @author Paul Magne Lunde, Visma Consulting
 */
public class DokprodV3Client extends AbstractVersionedClient<DokumentproduksjonV3> {

    private static final String WSDL = "/wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v3/Binding.wsdl";

    @Override
    protected DokumentproduksjonV3 createClient(String env) throws Exception {
        DokumentproduksjonV3_Service service = new DokumentproduksjonV3_Service(new org.springframework.core.io.ClassPathResource(WSDL).getURL(),
                new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v3/Binding", "Dokumentproduksjon_v3"));
        DokumentproduksjonV3 port = service.getDokumentproduksjonV3Port();
        ((BindingProvider) port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, getWebservice(env));

        Client client = ClientProxy.getClient(port);
        //client.getOutInterceptors().addAll(wsSAMLSecurityConfigurer.getWsSAMLSecurityInterceptors());
        client.getOutInterceptors().add(new SystemSAMLOutInterceptor());
        return port;
    }

    @Override
    protected WebVersion getVersion() {
        return DokprodVersion.V3;
    }
}
