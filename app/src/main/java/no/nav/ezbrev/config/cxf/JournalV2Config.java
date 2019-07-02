package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.consumer.FasitConsumer;

public class JournalV2Config {


    private final ServiceuserAlias serviceuserAlias;

    private final DokumentproduksjonInfoV1Timeouts timeouts;

    private final NavAppCertAlias navAppCertAlias;

    private final FasitConsumer fasitConsumer;

    public JournalV2Config(ServiceuserAlias serviceuserAlias, DokumentproduksjonInfoV1Timeouts timeouts, NavAppCertAlias navAppCertAlias, FasitConsumer fasitConsumer) {
        this.serviceuserAlias = serviceuserAlias;
        this.timeouts = timeouts;
        this.navAppCertAlias = navAppCertAlias;
        this.fasitConsumer = fasitConsumer;
    }
}