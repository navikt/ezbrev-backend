package no.nav.ezbrev.security.internal;

import no.nav.ezbrev.exception.EzbrevRestException;
import no.nav.ezbrev.exception.RestErrorCode;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class Sikkerhetsbegrensning extends EzbrevRestException {
	public Sikkerhetsbegrensning(String message) {
		super(message);
	}

	public Sikkerhetsbegrensning(String message, Throwable cause) {
		super(message, cause);
	}

	@Override
	public RestErrorCode getErrorCode() {
		return RestErrorCode.SIKKERHETSBEGRENSNING;
	}
}
