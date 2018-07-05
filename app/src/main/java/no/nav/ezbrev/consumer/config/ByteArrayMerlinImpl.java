package no.nav.ezbrev.consumer.config;

import org.apache.wss4j.common.crypto.Merlin;
import org.apache.wss4j.common.crypto.PasswordEncryptor;
import org.apache.wss4j.common.ext.WSSecurityException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;

/**
 * A Merlin implementation that loads keystore from byte-array
 *
 * @author Roar Bjurstrom, Visma Consulting.
 */
public class ByteArrayMerlinImpl extends Merlin {

	public void loadFromBytes(byte[] bytes, String keyStorePassword, PasswordEncryptor encryptor)
			throws IOException, WSSecurityException {
		this.***passord=gammelt_passord***;
		this.private***passord=gammelt_passord***;

		try (InputStream is = new ByteArrayInputStream(bytes)) {
			String passwd = decryptPassword(keyStorePassword, passwordEncryptor);
			String type = KeyStore.getDefaultType();
			keystore = load(is, passwd, null, type);
		}
	}


}
