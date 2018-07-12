package no.nav.ezbrev.security.internal;

import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsImpl;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;

import java.util.Collection;

/**
 * Maps Ldap User Details
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
public class EzbrevUserdetailsMapper extends LdapUserDetailsMapper {

	public static final String SURNAME_ATTRIBUTE = "sn";
	public static final String GIVEN_NAME_ATTRIBUTE = "givenName";

	@Override
	public UserDetails mapUserFromContext(DirContextOperations ctx, String username, Collection<? extends GrantedAuthority> authorities) {
		LdapUserDetailsImpl.Essence essence = new LdapUserDetailsImpl.Essence(ctx);
		essence.setUsername(username);
		essence.setAuthorities(authorities);
		essence.setDn(getDisplayName(ctx));
		return essence.createUserDetails();
	}

	private String getDisplayName(DirContextOperations ctx) {
		if (ctx.attributeExists(GIVEN_NAME_ATTRIBUTE) && ctx.attributeExists(SURNAME_ATTRIBUTE)) {
			return ctx.getStringAttributes(GIVEN_NAME_ATTRIBUTE)[0] + " " + ctx.getStringAttributes(SURNAME_ATTRIBUTE)[0];
		} else {
			return ctx.getNameInNamespace();
		}
	}
}
