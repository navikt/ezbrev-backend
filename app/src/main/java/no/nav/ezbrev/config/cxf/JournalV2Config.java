package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class JournalV2Config {

    @Bean
    public JournalV2 journalV2(@Value("${journalv2.url}") String endpointurl,
                                                 final ServiceuserAlias serviceuserAlias,
                                                 final DokumentproduksjonInfoV1Timeouts timeouts,
                                                 final NavAppCertAlias navAppCertAlias) {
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
