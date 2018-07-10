package no.nav.ezbrev.service.fasit.to;

import lombok.Builder;
import lombok.Data;
import no.nav.ezbrev.util.Environment;

/**
 * @author Andreas Skomedal, Visma Consulting.
 * @author Janita Marielle Johansen, Visma Consulting.
 */
@Data
@Builder
public class Credential {

	private String name;
	private String username;
	private String password;
	private String keystoreAlias;
	private String keystorePassword;
	private byte[] keystore;
	private Environment env;

}
