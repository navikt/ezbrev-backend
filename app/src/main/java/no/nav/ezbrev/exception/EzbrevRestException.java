package no.nav.ezbrev.exception;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public abstract class EzbrevRestException extends RuntimeException {

	public EzbrevRestException(String message) {
		super(message);
	}

	public EzbrevRestException(String message, Throwable cause) {
		super(message, cause);
	}

	public abstract RestErrorCode getErrorCode();
}
