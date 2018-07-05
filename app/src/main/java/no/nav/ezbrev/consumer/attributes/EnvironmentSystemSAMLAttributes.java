package no.nav.ezbrev.consumer.attributes;

import no.nav.modig.core.domain.IdentType;

/**
 * @author Roar Bjurstrom, Visma Consulting.
 */
public class EnvironmentSystemSAMLAttributes implements SAMLAttributes {

	private String uuid;

	public EnvironmentSystemSAMLAttributes(String uuid) {
		this.uuid = uuid;
	}

	@Override
	public String getUid() {
		return uuid;
	}

	@Override
	public String getAuthenticationLevel() {
		return "0";
	}

	@Override
	public String getIdentType() {
		return IdentType.Systemressurs.name();
	}

	@Override
	public String getConsumerId() {
		return uuid;
	}

}
