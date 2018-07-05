package no.nav.ezbrev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 * testing something, ignore
 */
@Import(ApplicationConfig.class)
@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		System.setProperty("no.nav.modig.core.context.subjectHandlerImplementationClass",
				no.nav.modig.core.context.JbossSubjectHandler.class.getName());
		SpringApplication.run(Application.class, args);
	}

}
