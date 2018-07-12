package no.nav.ezbrev.security.internal;

import org.springframework.security.core.GrantedAuthority;

/**
 * Application Roles
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
public enum ApplicationRole implements GrantedAuthority {
	ROLE_READ, ROLE_ADMIN, ROLE_ANON;

	@Override
	public String getAuthority() {
		return name();
	}

}
