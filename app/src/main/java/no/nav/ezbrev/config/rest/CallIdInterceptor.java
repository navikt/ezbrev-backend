package no.nav.ezbrev.config.rest;


import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
public class CallIdInterceptor implements ClientHttpRequestInterceptor {

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
		request.getHeaders().set(MDCConstants.MDC_CALL_ID, MDC.get(MDCConstants.MDC_CALL_ID));
		return execution.execute(request, body);
	}
}
