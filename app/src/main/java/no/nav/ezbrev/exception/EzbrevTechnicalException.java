package no.nav.ezbrev.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
@Getter
public class EzbrevTechnicalException extends Exception {

	private String shortDescription = this.getClass().getSimpleName();
	private HttpStatusCode httpStatus = HttpStatus.OK;

	public EzbrevTechnicalException() {
	}

	public EzbrevTechnicalException(String message, String shortDescription) {
		super(message);
		this.shortDescription = shortDescription;
	}

	public EzbrevTechnicalException(String message) {
		super(message);
	}

	public EzbrevTechnicalException(String message, Throwable cause) {
		super(message, cause);
	}

	public EzbrevTechnicalException(String message, Throwable cause, String shortDescription, HttpStatusCode httpStatus) {
		super(message, cause);
		this.shortDescription = shortDescription;
		this.httpStatus = httpStatus;
	}

	public EzbrevTechnicalException(String message, Throwable cause, HttpStatusCode httpStatus) {
		super(message, cause);
		this.httpStatus = httpStatus;
	}

	public EzbrevTechnicalException(Throwable cause) {
		super(cause);
	}

	public EzbrevTechnicalException(Throwable cause, String shortDescription) {
		super(cause);
		this.shortDescription = shortDescription;
	}
}
