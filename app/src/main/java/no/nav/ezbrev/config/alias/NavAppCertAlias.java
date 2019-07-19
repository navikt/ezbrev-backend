package no.nav.ezbrev.config.alias;

import static no.nav.modig.security.ws.AbstractSAMLOutInterceptor.SYSTEM_PROPERTY_APPCERT_ALIAS;
import static no.nav.modig.security.ws.AbstractSAMLOutInterceptor.SYSTEM_PROPERTY_APPCERT_FILE;
import static no.nav.modig.security.ws.AbstractSAMLOutInterceptor.SYSTEM_PROPERTY_APPCERT_PASSWORD;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.annotation.PostConstruct;


/**
 * @author Joakim Bjørnstad, Jbit AS
 */
@Getter
@Setter
@Builder
@ToString
@ConfigurationProperties("srvezbrevcert")
@Validated
public class NavAppCertAlias {

	private String keystore;
	private String keystorealias;
	private String password;

	@PostConstruct
	public void postConstruct() {
		System.setProperty(SYSTEM_PROPERTY_APPCERT_FILE, keystore);
		System.setProperty(SYSTEM_PROPERTY_APPCERT_ALIAS, keystorealias);
		System.setProperty(SYSTEM_PROPERTY_APPCERT_PASSWORD, password);
	}


}