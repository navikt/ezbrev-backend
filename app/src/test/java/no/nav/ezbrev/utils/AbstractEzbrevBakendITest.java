package no.nav.ezbrev.utils;


import com.github.tomakehurst.wiremock.client.WireMock;
import jakarta.transaction.Transactional;
import no.nav.ezbrev.config.mdc.MDCConstants;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.core.AutoConfigureCache;
import org.springframework.boot.test.autoconfigure.data.ldap.AutoConfigureDataLdap;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.cache.CacheManager;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;

import java.util.UUID;

import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.NONE;


@SpringBootTest(webEnvironment = NONE)
@AutoConfigureWireMock(port = 0)
@AutoConfigureDataJpa
@AutoConfigureTestDatabase
@AutoConfigureTestEntityManager
@AutoConfigureCache
@AutoConfigureDataLdap
@Transactional
public class AbstractEzbrevBakendITest {

	@Autowired
	protected TestRestTemplate testRestTemplate;

	@Autowired
	protected CacheManager cacheManager;
	private final String CALL_ID = UUID.randomUUID().toString();

	@BeforeEach
	public void setUp() {
		WireMock.resetToDefault();
		WireMock.resetAllRequests();
		MDC.put(MDCConstants.MDC_CALL_ID, CALL_ID);
		cacheManager.getCache(BREVMALER_CACHENAME).clear();

	}


}


