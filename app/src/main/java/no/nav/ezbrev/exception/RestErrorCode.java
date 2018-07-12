package no.nav.ezbrev.exception;


import org.springframework.http.HttpStatus;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public enum RestErrorCode {
	INGEN_GODKJENT_BREVDATA(HttpStatus.BAD_REQUEST),
	FANT_IKKE_DOKUMENT(HttpStatus.INTERNAL_SERVER_ERROR),
	XML_VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
	SIKKERHETSBEGRENSNING(HttpStatus.FORBIDDEN);

	private HttpStatus httpCode;

	RestErrorCode(HttpStatus httpCode) {
		this.httpCode = httpCode;
	}

	public int getHttpCode() {
		return httpCode.value();
	}
}
