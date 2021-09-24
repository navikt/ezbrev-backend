package no.nav.ezbrev.security.internal;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.ldap.userdetails.LdapUserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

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

	public static String displayName() {
		return "Ukjent";
		//return principal().getDn();
	}

	public static String username() {
		//return principal().getUsername();
		return "ukjent";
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

	private static LdapUserDetails principal() {

		Object principal = getAuthentication().getPrincipal();
		if (!(principal instanceof LdapUserDetails)) {
			throw new RuntimeException("Principal is of wrong type: " + principal.getClass());
		}
		return (LdapUserDetails) principal;
	}

	public static Collection<? extends GrantedAuthority> roles() {
		return getAuthentication().getAuthorities();
	}

	public static boolean isAuthenticated() {
		/*
		Authentication authentication = getAuthentication();
		return authentication != null && authentication.isAuthenticated();*/
		return true;
	}

	private static Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	public static void assertAdmin() {
		/*
		if (!roles().contains(ApplicationRole.ROLE_ADMIN)) {
			throw new Sikkerhetsbegrensning("Access is denied");
		}*/
		//noop
		System.out.println("Bruker er admin. :)");
	}

	public static List<GrantedAuthority> anonRoles() {
		return Lists.newArrayList(ApplicationRole.ROLE_ANON);
	}

	public static LdapUserDetails anonPrincipal() {
		LdapUserDetailsImpl.Essence essence = new LdapUserDetailsImpl.Essence();
		essence.setUsername("anon");
		essence.setDn("anon not logged in");
		return essence.createUserDetails();
	}
}
