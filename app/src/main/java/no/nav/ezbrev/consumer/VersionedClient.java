package no.nav.ezbrev.consumer;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public interface VersionedClient {

	boolean isActive(String env);
}
