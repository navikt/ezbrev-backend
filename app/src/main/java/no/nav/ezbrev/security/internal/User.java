package no.nav.ezbrev.security.internal;

import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
public class User {

	private String displayName;
	private String username;
	private Set<String> roles;

	public User(String displayName, String username) {
		this.displayName = displayName;
		this.username = username;
		this.roles = new HashSet<>(Arrays.asList("0000-GA-Fjernarbeidspinne"));
	}

	public static User getUser() {
		return new User ("Ukjent", "Ukjent") ;
	}

	/**
	 * Get full username, which consists of "username - displayName"
	 *
	 * @return the username
	 */
	public static String fullUsername() {
		return "ukjent";
	}

	public static boolean isAuthenticated() {
		return true;
	}

}
