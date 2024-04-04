package no.nav.ezbrev.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@ResponseStatus(value = BAD_REQUEST)
@Getter
public class EzbrevFunctionalException extends Exception {

	private String shortDescription = this.getClass().getSimpleName();
	private HttpStatusCode httpStatus = HttpStatus.OK;

	public EzbrevFunctionalException(String message, Throwable cause, String shortDescription, HttpStatusCode httpStatus) {
		super(message, cause);
		this.shortDescription = shortDescription;
		this.httpStatus = httpStatus;
	}

	public EzbrevFunctionalException(String message) {
		super(message);

	}

	public EzbrevFunctionalException(String message, Throwable cause, HttpStatus httpStatus) {
		super(message, cause);
		this.httpStatus = httpStatus;
	}

	public EzbrevFunctionalException(String message, HttpStatusCode httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
	}

	public EzbrevFunctionalException(String message, Throwable cause) {
		super(message, cause);

	}
}
