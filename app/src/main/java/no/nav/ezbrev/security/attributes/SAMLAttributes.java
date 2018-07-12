package no.nav.ezbrev.security.attributes;

/**
 * @author Roar Bjurstrom, Visma Consulting.
 */
public interface SAMLAttributes {
	String getUid();

	String getAuthenticationLevel();

	String getIdentType();

	String getConsumerId();
}
