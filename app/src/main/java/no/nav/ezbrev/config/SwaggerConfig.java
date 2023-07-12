package no.nav.ezbrev.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

	@Bean
	public GroupedOpenApi api() {
		return GroupedOpenApi.builder()
				.group("Rest")
				.pathsToMatch("/rest/**")
				.build();
	}

	@Bean
	public GroupedOpenApi internalApi() {
		return GroupedOpenApi.builder()
				.group("Selftest")
				.pathsToMatch("/internal/**")
				.build();
	}

	@Bean
	public OpenAPI customOpenAPI(@Value("${APP_VERSION}") String appVersion) {
		return new OpenAPI()
				.info(new Info()
						.title("Ez-Brev")
						.version(appVersion)
						.contact(new Contact()
								.name("Team Dokumenthåndtering")
								.email("teamdokumenthandtering@nav.no")));
	}

}