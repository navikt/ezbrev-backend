package no.nav.ezbrev.selftest.support;

import com.google.common.base.Throwables;
import no.nav.ezbrev.consumer.multienv.Environment;
import org.springframework.util.StopWatch;

public abstract class AbstractSelftest {

	private final String name;
	private final String description;

	public AbstractSelftest(String name, Environment env) {
		this(name, env.name());
	}

	public AbstractSelftest(String name, String description) {
		this.name = name;
		this.description = description;
	}

	protected abstract void doCheck() throws Exception;

	protected String getName() {
		return name;
	}

	protected String getDescription() {
		return description;
	}

	/**
	 * Override to false if test should return warning on failure
	 */
	protected boolean isVital() {
		return true;
	}

	public SelftestCheck check() {
		SelftestCheck check = new SelftestCheck();
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		try {
			doCheck();
		} catch (Exception e) {
			@SuppressWarnings("ThrowableResultOfMethodCallIgnored")
			Throwable rootCause = Throwables.getRootCause(e);
			if (rootCause != null) {
				check.setErrorMessage(rootCause.getMessage());
			} else {
				check.setErrorMessage(e.getMessage());
			}
			check.setStackTrace(Throwables.getStackTraceAsString(e));
			check.setResult(isVital() ? Result.ERROR : Result.WARNING);
		}
		stopWatch.stop();
		check.setResponseTime(stopWatch.getTotalTimeMillis());
		check.setDescription(getDescription());
		check.setEndpoint(getName());
		return check;
	}
}
