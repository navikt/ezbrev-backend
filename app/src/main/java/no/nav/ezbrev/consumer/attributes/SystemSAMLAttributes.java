package no.nav.ezbrev.consumer.attributes;

import no.nav.modig.core.domain.ConsumerId;
import no.nav.modig.core.domain.IdentType;

/**
 * @author Roar Bjurstrom, Visma Consulting.
 */
public class SystemSAMLAttributes implements SAMLAttributes {

	@Override
	public String getUid() {
		return new ConsumerId().getConsumerId();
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
		return new ConsumerId().getConsumerId();
	}
}