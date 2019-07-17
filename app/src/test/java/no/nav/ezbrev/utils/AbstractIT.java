/*
package no.nav.ezbrev.utils;


import com.github.tomakehurst.wiremock.client.WireMock;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.freg.security.oidc.auth.common.OidcTokenAuthentication;
import no.nav.freg.security.oidc.idp.validation.ValidationResult;
import no.nav.freg.security.test.oidc.tools.OidcTestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.slf4j.MDC;
import org.springframework.boot.test.autoconfigure.core.AutoConfigureCache;
import org.springframework.boot.test.autoconfigure.data.ldap.AutoConfigureDataLdap;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.cache.CacheManager;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.RequestBuilder;

import javax.inject.Inject;
import javax.servlet.ServletContext;
import javax.transaction.Transactional;
import java.util.UUID;

import static no.nav.ezbrev.config.cache.CacheConfig.BREVMALER_CACHENAME;


@RunWith(SpringRunner.class)
@AutoConfigureWireMock(port=0)
@AutoConfigureDataJpa
@AutoConfigureTestDatabase
@AutoConfigureTestEntityManager
@AutoConfigureCache
@AutoConfigureDataLdap
@Transactional
public class AbstractIT {

	@Inject
	protected TestRestTemplate testRestTemplate;

	@Inject
	protected OidcTestService oidcTestService;

	@Inject
	protected CacheManager cacheManager;
	private String CALL_ID = UUID.randomUUID().toString();


	@BeforeEach
	public void setUp() {
		WireMock.resetToDefault();
		WireMock.resetAllRequests();
		MDC.put(MDCConstants.MDC_CALL_ID, CALL_ID);
		SecurityContextHolder.getContext()
				.setAuthentication(new OidcTokenAuthentication("test", "test", ValidationResult.builder().build()));
		cacheManager.getCache(BREVMALER_CACHENAME).clear();

	}



}


*/
