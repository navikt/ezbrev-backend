package no.nav.ezbrev.monitor;

import no.nav.ezbrev.exception.EzbrevFunctionalException;

public class MetricUtils {
	public static boolean isFunctionalException(Throwable e) {
		return e instanceof EzbrevFunctionalException;
	}

}
