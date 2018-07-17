package no.nav.ezbrev.security;

import no.nav.ezbrev.security.internal.EzbrevAuthoritiesMapper;
import no.nav.ezbrev.security.internal.EzbrevUserdetailsMapper;
import no.nav.ezbrev.security.internal.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;

/**
 * Spring security through LDAP with basic auth
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Order(1)
public class WebSecurity extends WebSecurityConfigurerAdapter {

	@Value("${ldap.url}")
	private String ldapUrl;
	@Value("${ldap.domain}")
	private String ldapDomain;
	@Value("${ldap.basedn}")
	private String ldapBase;

	@Value("${ezbrev.security.disable}")
	private Boolean disable;

	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.authenticationProvider(authenticationProvider());
	}

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.csrf().disable();
//		if (!disable) {
//			http.authorizeRequests()
//					.antMatchers(HttpMethod.OPTIONS, "/donna/**").permitAll()
//					.antMatchers("/donna/**").hasRole("READ")
//					.and().httpBasic()
//					.and().anonymous()
//					.principal(User.anonPrincipal())
//					.authorities(User.anonRoles());
//					.authorities(User.anonRoles());
//		}
		if (!disable) {
			http.authorizeRequests()
					.antMatchers(HttpMethod.OPTIONS, "/rest/**").permitAll()
					.antMatchers("/rest/**").hasRole("READ")
						.and().httpBasic()
					.and().anonymous()
						.principal(User.anonPrincipal())
						.authorities(User.anonRoles());
		}
	}

	@Bean
	public ActiveDirectoryLdapAuthenticationProvider authenticationProvider() {
		ActiveDirectoryLdapAuthenticationProvider provider =
				new ActiveDirectoryLdapAuthenticationProvider(ldapDomain, ldapUrl, ldapBase);
		provider.setAuthoritiesMapper(authoritiesMapper());
		provider.setUserDetailsContextMapper(userDetailsMapper());
		provider.setUseAuthenticationRequestCredentials(true);
		provider.setConvertSubErrorCodesToExceptions(true);
        provider.setSearchFilter("(&(objectClass=user)(|(sAMAccountName={1})(userPrincipalName={0})(mail={0})))");
		return provider;
	}

	@Bean
	public GrantedAuthoritiesMapper authoritiesMapper() {
		return new EzbrevAuthoritiesMapper();
	}

	@Bean
	public LdapUserDetailsMapper userDetailsMapper() {
		return new EzbrevUserdetailsMapper();
	}
}
