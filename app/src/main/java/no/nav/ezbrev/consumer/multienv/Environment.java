package no.nav.ezbrev.consumer.multienv;

import java.util.Arrays;
import java.util.List;

public enum Environment {
	// Dokprod sine miljø i følge git-commit efefa2e4
	Q0("q"), Q1("q"), Q2("q"), Q4("q"), Q5("q"), T0("t"), T2("t"), T4("t");

	private final String envclass;

	Environment(String envclass) {
		this.envclass = envclass;
	}

	public String getEnvClass() {
		return envclass;
	}

	public static final List<String> environmentsForDisplay = Arrays.stream(Environment.values()).map(Environment::name).map(String::toLowerCase).toList();
}
