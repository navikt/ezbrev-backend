package no.nav.ezbrev;

import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.security.internal.User;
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

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Bootstrap for Servlet 3.0+ configuration
 * <p>
 * Main webapp entry point. Replaces web.xml
 */
@Configuration
@EnableAutoConfiguration
@Import({ApplicationConfig.class})
public class EzbrevInitializer extends SpringBootServletInitializer {

	@Override
	public void onStartup(ServletContext servletContext) throws ServletException {
		super.onStartup(servletContext);
	}

	@Bean
	public WebMvcConfigurer dispatcherServletConfigurer() {
		return new WebMvcConfigurer() {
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
		public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)  {
			if (User.isAuthenticated()) {
				MDC.put(Constants.USER_ID, User.fullUsername());
			} else {
				MDC.put(Constants.USER_ID, "not authenticated");
			}
			return true;
		}

		@Override
		public void postHandle(HttpServletRequest request, HttpServletResponse response,
							   Object handler, ModelAndView modelAndView) {

		}

		@Override
		public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
			MDC.remove(Constants.USER_ID);
		}
	}
}
