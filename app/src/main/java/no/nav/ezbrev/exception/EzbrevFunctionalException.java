package no.nav.ezbrev.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.IOException;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@ResponseStatus(value = HttpStatus.BAD_REQUEST)
@Getter
public class EzbrevFunctionalException extends Exception {

	private String shortDescription = this.getClass().getSimpleName();
	private HttpStatus httpStatus = HttpStatus.OK;

	public EzbrevFunctionalException(String message, Throwable cause, String shortDescription, HttpStatus httpStatus) {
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

	public EzbrevFunctionalException(String message, HttpStatus httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
	}
	public EzbrevFunctionalException(String message, Throwable cause) {
		super(message,cause);

	}
}
