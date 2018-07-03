package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import no.nav.tjeneste.domene.brevogarkiv.dokumentproduksjoninfo.v1.DokumentproduksjonInfoV1;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


@Configuration
public class DokumentProduksjonInfoConfig {

    @Bean
    public DokumentproduksjonInfoV1 dokumentproduksjonInfoV1(@Value("${dokumentproduksjoninfo-v1.endpointurl}") String endpointurl,
                                                             final ServiceuserAlias serviceuserAlias,
                                                             final DokumentproduksjonInfoV1Timeouts timeouts,
                                                             final NavAppCertAlias navAppCertAlias) {
        navAppCertAlias.postConstruct();
        JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();
        clientFactory.setServiceClass(DokumentproduksjonInfoV1.class);
        clientFactory.setAddress(endpointurl);
        clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));
        clientFactory.setOutInterceptors(Arrays.asList(
                new CxfTimeoutOutInterceptor(timeouts.getDefaultReceiveTimeoutms(), timeouts.getOperationsTimeouts()),
                wss4JOutInterceptor(serviceuserAlias))
        );
        return (DokumentproduksjonInfoV1) clientFactory.create();
    }

    private WSS4JOutInterceptor wss4JOutInterceptor(ServiceuserAlias serviceuserAlias) {
        Map<String, Object> properties = new HashMap<>();
        properties.put(WSHandlerConstants.ACTION, WSHandlerConstants.USERNAME_TOKEN);
        properties.put(WSHandlerConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
        properties.put(WSHandlerConstants.USER, serviceuserAlias.getUsername());
        properties.put(WSHandlerConstants.PW_CALLBACK_REF, new SystemuserPasswordCallback(serviceuserAlias.getPassword()));
        return new WSS4JOutInterceptor(properties);
    }

}
