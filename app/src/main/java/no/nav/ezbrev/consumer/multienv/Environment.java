package no.nav.ezbrev.consumer.multienv;

import java.util.Arrays;
import java.util.List;

public enum Environment {
	Q1,
	Q2,
	Q4,
	Q5;

	public static final List<String> environmentsForDisplay = Arrays.stream(Environment.values()).map(Environment::name).map(String::toLowerCase).toList();
}
