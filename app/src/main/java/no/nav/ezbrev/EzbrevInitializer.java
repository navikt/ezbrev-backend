package no.nav.ezbrev;

import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.security.WebSecurity;
import no.nav.ezbrev.security.internal.User;
import no.nav.modig.testcertificates.TestCertificates;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Bootstrap for Servlet 3.0+ configuration
 * <p>
 * Main webapp entry point. Replaces web.xml
 *
 * @author Andreas Skomedal, Visma Consulting
 */
@Configuration
@EnableAutoConfiguration
@Import({ApplicationConfig.class, WebSecurity.class})
public class EzbrevInitializer extends SpringBootServletInitializer {

	@Override
	public void onStartup(ServletContext servletContext) throws ServletException {
		super.onStartup(servletContext);
		TestCertificates.setupKeyAndTrustStore();
	}

	@Bean
	public WebMvcConfigurerAdapter dispatcherServletConfigurer() {
		return new WebMvcConfigurerAdapter() {
			@Override
			public void addResourceHandlers(ResourceHandlerRegistry registry) {
				// static content for react
				registry.addResourceHandler("/*");
			}

			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
						.allowedMethods(HttpMethod.GET.name(),
								HttpMethod.HEAD.name(), HttpMethod.POST.name(),
								HttpMethod.PUT.name(), HttpMethod.DELETE.name());
			}

			@Override
			public void addInterceptors(InterceptorRegistry registry) {
				registry.addInterceptor(new MDCInterceptor());
			}
		};
	}

	private static class MDCInterceptor implements HandlerInterceptor {
		@Override
		public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
			if (User.isAuthenticated()) {
				MDC.put(Constants.USER_ID, User.fullUsername());
			} else {
				MDC.put(Constants.USER_ID, "not authenticated");
			}
			return true;
		}

		@Override
		public void postHandle(HttpServletRequest request, HttpServletResponse response,
							   Object handler, ModelAndView modelAndView) throws UnsupportedOperationException {

		}

		@Override
		public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
			MDC.remove(Constants.USER_ID);
		}
	}
}
