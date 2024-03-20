package no.nav.ezbrev.exception;

public class MetaforceException extends RuntimeException {

	public MetaforceException(String route, String errorMessage) {
		super("Exception from metaforce on route[" + route + "]: " + errorMessage);
	}
}
