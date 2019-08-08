package no.nav.ezbrev.consumer.dokprod;

import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.ezbrev.consumer.AbstractVersionedClient;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.ezbrev.service.fasit.WebVersion;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.DokumentproduksjonV3;
import org.apache.cxf.Bus;
import org.apache.cxf.interceptor.LoggingInInterceptor;
import org.apache.cxf.interceptor.LoggingOutInterceptor;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;

import javax.inject.Inject;
import javax.xml.namespace.QName;

/**
 * @author Paul Magne Lunde, Visma Consulting
 */
public class DokprodV3Client extends AbstractVersionedClient<DokumentproduksjonV3> {

    private static final String WSDL = "/wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v3/Binding.wsdl";

    @Inject
    private STSConfig stsConfig;

    @Inject
    private Bus bus;

    @Override
    protected DokumentproduksjonV3 createClient(String env) throws Exception {

        JaxWsProxyFactoryBean factoryBean = new JaxWsProxyFactoryBean();
        factoryBean.setBus(bus);
        factoryBean.setEndpointName(new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v3/Binding", "Dokumentproduksjon_v3Port"));
        factoryBean.setServiceName(new QName("http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v3/Binding", "Dokumentproduksjon_v3"));
        factoryBean.setWsdlLocation(new org.springframework.core.io.ClassPathResource(WSDL).getURL().toString());
        factoryBean.setAddress(getWebservice(env));
        factoryBean.getFeatures().add(new WSAddressingFeature());



        LoggingOutInterceptor outInterceptor = new LoggingOutInterceptor();
        outInterceptor.setPrettyLogging(true);
        factoryBean.getOutInterceptors().add(outInterceptor);


        LoggingInInterceptor interceptor = new LoggingInInterceptor();
        outInterceptor.setPrettyLogging(true);
        factoryBean.getInInterceptors().add(interceptor);

        DokumentproduksjonV3 port = factoryBean.create(DokumentproduksjonV3.class);



        stsConfig.configureSTS(port);
        return port;
    }

    @Override
    protected WebVersion getVersion() {
        return DokprodVersion.V3;
    }
}
