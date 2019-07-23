package no.nav.ezbrev.monitor;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class MetricUtils {


	private final MeterRegistry meterRegistry;
	public static String EZBREV_REQUEST_FUNCTIONAL_COUNTER="ezbrev_request_functional_counter";
	public static String EZBREV_REQUEST_FUNCTIONAL_EXCEPTION_COUNTER ="ezbrev_request_functional_exception_counter";
	public static String EZBREV_CONSUMER_REQUEST_FUNCTIONAL_COUNTER="ezbrev_consumer_request_counter";
	public static String EZBREV_CONSUMER_REQUEST_FUNCTIONAL_EXCEPTION_COUNTER="ezbrev_consumer_request_exception_counter";

	public MetricUtils(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void incrementExceptionCounter(String counterName, Throwable throwable, String... otherParameters){
		Counter.builder("ezbrev_exception")
				.tags("error_type",isFunctionalException(throwable)? "functional":"technical")
				.tags("exception",throwable.getClass().getSimpleName())
				.tags(otherParameters)
				.register(meterRegistry)
				.increment();
	}

	public static boolean isFunctionalException(Throwable e) {
		return e instanceof EzbrevFunctionalException;
	}


}
