package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.journal.v2.binding.JournalV2;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class JournalV2Config {

    @Inject
    private ServiceuserAlias serviceuserAlias;

    @Inject
    private DokumentproduksjonInfoV1Timeouts timeouts;

    @Inject
    private NavAppCertAlias navAppCertAlias;

    @Inject
    private FasitConsumer fasitConsumer;

    public JournalV2 getjournalV2(String env) {
        String endpointurl = fasitConsumer.getJoarkJournalUrl(env) + "/v2";
        System.out.println(endpointurl);
        navAppCertAlias.postConstruct();
        JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();
        clientFactory.setServiceClass(JournalV2.class);
        clientFactory.setAddress(endpointurl);
        clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));
        clientFactory.setOutInterceptors(Arrays.asList(
                new CxfTimeoutOutInterceptor(timeouts.getDefaultReceiveTimeoutms(), timeouts.getOperationsTimeouts()),
                new SystemSAMLOutInterceptor())
        );
        return (JournalV2) clientFactory.create();
    }

}