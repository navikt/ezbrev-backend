package no.nav.ezbrev.security.internal;


import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;

import java.util.Collection;
import java.util.Map;

import static java.util.stream.Collectors.toList;
import static no.nav.ezbrev.security.internal.ApplicationRole.ROLE_ADMIN;
import static no.nav.ezbrev.security.internal.ApplicationRole.ROLE_READ;

/**
 * Maps from AD roles to Ezbrev roles
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
public class EzbrevAuthoritiesMapper implements GrantedAuthoritiesMapper, InitializingBean {

	@Value("${ezbrev.security.leserolle}")
	private String leseRoleAD;
	@Value("${ezbrev.security.adminrolle}")
	private String adminRoleAD;

	@Value("${ezbrev.security.disable}")
	private Boolean disable;

	private Map<String, ApplicationRole> roles = Maps.newHashMap();

	@Override
	public Collection<? extends GrantedAuthority> mapAuthorities(Collection<? extends GrantedAuthority> collection) {
		if (disable) {
			return Sets.newHashSet(ROLE_READ, ROLE_ADMIN);
		}
		return collection.stream().map(ga -> roles.get(ga.getAuthority())).filter(ga -> ga != null).distinct().collect(toList());
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		roles.clear();
		for (String rolle : leseRoleAD.split(",")) {
			roles.put(rolle, ROLE_READ);
		}
		for (String rolle : adminRoleAD.split(",")) {
			roles.put(rolle, ROLE_ADMIN);
		}
	}
}
