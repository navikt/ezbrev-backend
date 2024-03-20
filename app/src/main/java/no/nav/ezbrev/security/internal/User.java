package no.nav.ezbrev.security.internal;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Object containing user info, also contains static methods to access user info
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Setter
@Getter
public class User {

	private String displayName;
	private String username;
	private Set<String> roles;

	public User(String displayName, String username, Collection<? extends GrantedAuthority> roles) {
		this.displayName = displayName;
		this.username = username;
		this.roles = new HashSet<>(Arrays.asList("0000-GA-Fjernarbeidspinne"));//roles.stream().map(GrantedAuthority::getAuthority).collect(toSet());
	}

	public static User getUser() {
		//return new User(displayName(), username(), roles());
		return new User ("Ukjent", "Ukjent", null) ;
	}

	/**
	 * Get full username, which consists of "username - displayName"
	 *
	 * @return the username
	 */
	public static String fullUsername() {
		/*LdapUserDetails principal = principal();
		String username = String.format("%s - %s", principal.getUsername(), principal.getDn());
		// 255 maxsize username, unlikely to be occurr
		username = StringUtils.left(username, 255);
		return username;*/
		return "ukjent";
	}

	public static boolean isAuthenticated() {
		/*
		Authentication authentication = getAuthentication();
		return authentication != null && authentication.isAuthenticated();*/
		return true;
	}

}
