package no.nav.ezbrev.metrics;

import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.springframework.stereotype.Component;

@Component
public class MetricUtils {


	public static boolean isFunctionalException(Throwable e) {
		return e instanceof EzbrevFunctionalException;
	}
}
