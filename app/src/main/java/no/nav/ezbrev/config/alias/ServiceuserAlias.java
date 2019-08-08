package no.nav.ezbrev.config.alias;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotEmpty;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Getter
@Setter
@ToString
@Builder
@ConfigurationProperties("serviceuser")
@AllArgsConstructor
@NoArgsConstructor
@Validated
public class ServiceuserAlias {

	@NotEmpty
	private String username;
	@NotEmpty
	private String password;

	@PostConstruct
	public void postConstruct() {
		System.setProperty("no.nav.modig.security.systemuser.username", username);
		System.setProperty("no.nav.modig.security.systemuser.password", password);
		System.setProperty("no.nav.modig.security.appcert.issuer", username);
	}
}
