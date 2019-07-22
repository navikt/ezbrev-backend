package no.nav.ezbrev.config;

import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.brevogarkiv.common.fasit.FasitUtils;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodV2Client;
import no.nav.ezbrev.consumer.dokprod.DokprodV3Client;
import no.nav.ezbrev.consumer.metaforce.MetawriteClient;
import no.nav.ezbrev.service.fasit.to.Credential;
import no.nav.ezbrev.util.Environment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FasitConfig {

    @Bean
    public FasitClient fasitClient(
            @Value("${SRVEZBREVFASIT.USERNAME}") String fasitUsername,
            @Value("${SRVEZBREVFASIT.PASSWORD}") String fasitPassword) {
        return new FasitClient(FasitUtils.FASIT_BASE_URL, fasitUsername, fasitPassword);
    }

    @Bean
    public DokprodV3Client dokprodV3Client() {
        return new DokprodV3Client();
    }

    @Bean
    public DokprodV2Client dokprodV2Client() {
        return new DokprodV2Client();
    }

    @Bean
    public Credential srvEzbrevU(FasitConsumer fasitConsumer) {
        return fasitConsumer.getCredentialAndCert(Environment.U);
    }

    @Bean
    public Credential srvEzbrevT(FasitConsumer fasitConsumer) {
        return fasitConsumer.getCredentialAndCert(Environment.T);
    }

    @Bean
    public Credential srvEzbrevQ(FasitConsumer fasitConsumer) {
        return fasitConsumer.getCredentialAndCert(Environment.Q);
    }

    @Bean
    public MetawriteClient metawriteClient() {
        return new MetawriteClient();
    }

}