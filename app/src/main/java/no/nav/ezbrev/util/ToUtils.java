package no.nav.ezbrev.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static java.time.format.DateTimeFormatter.ofPattern;
import static java.util.Locale.forLanguageTag;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class ToUtils {

	public static final DateTimeFormatter DATETIME_FORMAT = ofPattern("uuuu-MM-dd HH:mm:ss").withLocale(forLanguageTag("nb"));

	public static String format(LocalDateTime localDateTime) {
		return localDateTime.format(DATETIME_FORMAT);
	}
}
