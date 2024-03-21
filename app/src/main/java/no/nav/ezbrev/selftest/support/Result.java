package no.nav.ezbrev.selftest.support;

public enum Result {

	OK(0), WARNING(2), ERROR(1);

	public final int auraCode;

	Result(int auraCode) {
		this.auraCode = auraCode;
	}
}
