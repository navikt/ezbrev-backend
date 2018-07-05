package no.nav.ezbrev.consumer.attributes;

/**
 * @author Roar Bjurstrom, Visma Consulting.
 */
public interface SAMLEnvironmentValues {

	byte[] getKeystore();

	String getKeystorePassword();

	String getIssuerKeyName();

	String getIssuerKeyPassword();

	String getIssuerName();

	Boolean getSamlSendKeyValue();
}
