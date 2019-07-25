package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.tjeneste.virksomhet.journal.v2.binding.JournalV2;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;

@Component
public class JournalV2Config {

    private String ENDPOINTURL = "https://wasapp-TEMPLATE_ENV.adeo.no/joark/Journal/v2";
    private final ServiceuserAlias serviceuserAlias;

    private final DokumentproduksjonInfoV1Timeouts timeouts;

    private final NavAppCertAlias navAppCertAlias;
    private final STSConfig stsConfig;

    public JournalV2Config(ServiceuserAlias serviceuserAlias, DokumentproduksjonInfoV1Timeouts timeouts, NavAppCertAlias navAppCertAlias, STSConfig stsConfig) {
        this.serviceuserAlias = serviceuserAlias;
        this.timeouts = timeouts;
        this.navAppCertAlias = navAppCertAlias;
        this.stsConfig = stsConfig;
    }

    public JournalV2 getJournalV2(String env) {

        String endpointUrl = ENDPOINTURL.replace("TEMPLATE_ENV", env);

        serviceuserAlias.postConstruct();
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