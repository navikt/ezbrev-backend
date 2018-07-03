package no.nav.ezbrev.util;

/**
 * @author Roar Bjurstrom, Visma Consulting.
 */
public enum Environment {
	U, T, Q;

	public static Environment fromEnvrionment(String env) {
		return Environment.valueOf(env.substring(0, 1).toUpperCase());
	}

	public static Environment findEnvironmentFromUrl(String url) {
		String lowercaseUrl = url.toLowerCase();
		if (lowercaseUrl.contains("devillo.no")) {
			return Environment.U;
		} else if (lowercaseUrl.matches(matchAdeo("t")) || lowercaseUrl.matches(matchNais("t"))) {
			return Environment.T;
		} else if (lowercaseUrl.matches(matchAdeo("q")) || lowercaseUrl.matches(matchNais("q"))) {
			return Environment.Q;
		}
		throw new IllegalArgumentException("Invalid url=" + url);
	}

	private static String matchAdeo(String envClass) {
		return ".*app\\-" + envClass + "\\d+\\.adeo\\.no.*";
	}

	private static String matchNais(String envClass) {
		return ".*\\-" + envClass + "\\d+\\.nais\\.preprod\\.local.*";
	}

}
