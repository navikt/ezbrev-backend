package no.nav.ezbrev.config.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring boot security config for Basic Authentication and authorisation with LDAP users as authenthic users.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
		public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
			http.csrf().disable(); //Innloggingen er stateless og uten cookies, så dette er trygt.
			return http.build();
		}
}
