package no.nav.ezbrev.config;

import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.brevogarkiv.common.fasit.FasitUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FasitConfig {

    @Bean
    public FasitClient fasitClient(
            @Value("${SRVESBREV_FASIT.USERNAME}") String fasitUsername,
            @Value("${SRVEZBREV_FASIT.PASSWORD}") String fasitPassword) {
        return new FasitClient(FasitUtils.FASIT_BASE_URL, fasitUsername, fasitPassword);

    }
    @Bean
    public FasitClient fasitClient() {
        return new FasitClient(FasitUtils.FASIT_BASE_URL, "hei", "ghojf");

    }
}

