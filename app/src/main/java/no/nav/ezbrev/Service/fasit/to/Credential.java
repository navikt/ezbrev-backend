package no.nav.ezbrev.Service.fasit.to;

import no.nav.ezbrev.util.Environment;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class Credential {

	private String name;

	private String username;
	private String password;

	private String keystoreAlias;
	private String keystorePassword;
	private byte[] keystore;

	private Environment env;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.***passord=gammelt_passord***;
	}

	public String getKeystoreAlias() {
		return keystoreAlias;
	}

	public void setKeystoreAlias(String keystoreAlias) {
		this.keystoreAlias = keystoreAlias;
	}

	public String getKeystorePassword() {
		return keystorePassword;
	}

	public void setKeystorePassword(String keystorePassword) {
		this.keystore***passord=gammelt_passord***;
	}

	public byte[] getKeystore() {
		return keystore;
	}

	public void setKeystore(byte[] keystore) {
		this.keystore = keystore;
	}

	public void setEnv(Environment env) {
		this.env = env;
	}

	public Environment getEnv() {
		return env;
	}

	public static class CredentialBuilder {
		private String name;
		private String username;
		private String password;
		private String keystoreAlias;
		private String keystorePassword;
		private byte[] keystore;
		private Environment env;

		private CredentialBuilder() {
		}

		public static CredentialBuilder with() {
			return new CredentialBuilder();
		}

		public CredentialBuilder name(String name) {
			this.name = name;
			return this;
		}

		public CredentialBuilder username(String username) {
			this.username = username;
			return this;
		}

		public CredentialBuilder password(String password) {
			this.***passord=gammelt_passord***;
			return this;
		}

		public CredentialBuilder keystoreAlias(String keystoreAlias) {
			this.keystoreAlias = keystoreAlias;
			return this;
		}

		public CredentialBuilder keystorePassword(String keystorePassword) {
			this.keystore***passord=gammelt_passord***;
			return this;
		}

		public CredentialBuilder keystore(byte[] keystore) {
			this.keystore = keystore;
			return this;
		}

		public CredentialBuilder env(Environment env) {
			this.env = env;
			return this;
		}

		public Credential build() {
			Credential credential = new Credential();
			credential.setName(name);
			credential.setUsername(username);
			credential.setPassword(password);
			credential.setKeystoreAlias(keystoreAlias);
			credential.setKeystorePassword(keystorePassword);
			credential.setKeystore(keystore);
			credential.setEnv(env);
			return credential;
		}

	}

}
