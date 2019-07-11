package no.nav.ezbrev.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.IOException;

/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@ResponseStatus(value = HttpStatus.BAD_REQUEST)
@Getter
public class EzbrevFunctionalIoException extends IOException {

	private  String shortDescription = this.getClass().getSimpleName();
	private HttpStatus httpStatus = HttpStatus.OK;

	public EzbrevFunctionalIoException(String message, Throwable cause ,String shortDescription, HttpStatus httpStatus) {
		super(message,cause);
		this.shortDescription = shortDescription;
		this.httpStatus = httpStatus;
	}

	public EzbrevFunctionalIoException(String message, Throwable cause,HttpStatus httpStatus) {
		super(message, cause);
		this.shortDescription = shortDescription;
		this.httpStatus = httpStatus;
	}

	public EzbrevFunctionalIoException(String message) {
		super(message);

	}
	public EzbrevFunctionalIoException(String message, Throwable cause) {
		super(message, cause);

	}

	public EzbrevFunctionalIoException(String message,  HttpStatus httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
	}
}
