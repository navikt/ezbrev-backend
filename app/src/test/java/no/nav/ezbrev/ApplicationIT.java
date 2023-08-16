package no.nav.ezbrev;

import no.nav.ezbrev.config.EnvironmentServiceLookupConfig;
import no.nav.ezbrev.consumer.multienv.Environment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {Application.class, TestConfig.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@AutoConfigureTestEntityManager
@Transactional
@ActiveProfiles("test")
public class ApplicationIT {

	@Autowired
	private TestRestTemplate testRestTemplate;

	@Resource
	EnvironmentServiceLookupConfig environmentServiceLookup;

	@Test
	public void shouldStartApp() {

		ResponseEntity<String> liveness = testRestTemplate.getForEntity("/actuator/health/liveness", String.class);
		assertThat(liveness.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(liveness.getBody()).contains("UP");
	}

	@Test
	public void environmentServiceLookupShouldBeCorrectlyPopulated() {
		assertThat(environmentServiceLookup.environments()).isNotNull();
		assertThat(environmentServiceLookup.environments().entrySet()).hasSize(4);

		var q1Config = environmentServiceLookup.environments().get(Environment.Q1.name());
		assertThat(q1Config).isNotNull();

		assertThat(q1Config.dokumentproduksjonUri()).isNotBlank();
		assertThat(q1Config.dokumenttypeinfoUri()).contains("dokmet-q1");

		assertThat(q1Config.dokprodDS()).isNotNull();
		assertThat(q1Config.dokprodDS().username()).contains("dokprod");
		assertThat(q1Config.dokprodDS().password()).contains("12345678");
		assertThat(q1Config.dokprodDS().jdbcUrl()).contains("jdbc:dokprodds");
	}
}