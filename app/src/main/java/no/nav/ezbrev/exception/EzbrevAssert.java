package no.nav.ezbrev.exception;

import no.nav.ezbrev.consumer.multienv.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;

public class EzbrevAssert {

	public static void notNull(@Nullable Object object, String message) throws EzbrevFunctionalException {
		if (object == null) {
			throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
		}
	}

	public static void notEmpty(@Nullable Collection<?> collection, String message) throws EzbrevFunctionalException {
		if (CollectionUtils.isEmpty(collection)) {
			throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
		}
	}

	public static void hasText(@Nullable String text, String message) throws EzbrevFunctionalException {
		if (!StringUtils.hasText(text)) {
			throw new EzbrevFunctionalException(message, new Exception(), message, HttpStatus.BAD_REQUEST);
		}
	}

	public static Environment getEnv(String env) throws EzbrevFunctionalException {
		try {
			return Environment.valueOf(env.toUpperCase());
		} catch (NullPointerException|IllegalArgumentException e) {
			throw new EzbrevFunctionalException("env=" + env + " er ugyldig", new Exception(), env + " er en ugyldig verdi for miljø", HttpStatus.BAD_REQUEST);
		}
	}
}

