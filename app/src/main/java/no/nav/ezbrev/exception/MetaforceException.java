package no.nav.ezbrev.exception;

import org.datacontract.schemas._2004._07.metaforce_common.InstanceErrorCodes;

/**
 * Exception caused by metaforce
 *
 * @author Joakim Bjørnstad, Visma Consulting
 */
public class MetaforceException extends RuntimeException {

	private InstanceErrorCodes errorCode;

	public MetaforceException(String route, String errorMessage) {
		super("Exception from metaforce on route[" + route + "]: " + errorMessage);
	}

	public MetaforceException(String route, String errorMessage, InstanceErrorCodes errorCode) {
		this(route, errorMessage);
		this.errorCode = errorCode;
	}

	public InstanceErrorCodes getErrorCode() {
		return errorCode;
	}
}
