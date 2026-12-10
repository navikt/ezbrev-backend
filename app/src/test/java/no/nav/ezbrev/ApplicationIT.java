package no.nav.ezbrev;

import jakarta.annotation.Resource;
import no.nav.ezbrev.config.EnvironmentServiceLookupConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import static no.nav.ezbrev.consumer.multienv.Environment.Q1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(classes = {Application.class, TestConfig.class}, webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("itest")
public class ApplicationIT {

	@Autowired
	private RestTestClient restTestClient;

	@Resource
	EnvironmentServiceLookupConfig environmentServiceLookup;

	@Test
	public void shouldStartApp() {
		// Respons skal være lik {"status":"UP"}
		restTestClient.get()
				.uri("/actuator/health/liveness")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.status").isEqualTo("UP");
	}

	@Test
	public void environmentServiceLookupShouldBeCorrectlyPopulated() {
		assertThat(environmentServiceLookup.environments()).isNotNull();
		assertThat(environmentServiceLookup.environments().entrySet()).hasSize(4);

		var q1Config = environmentServiceLookup.environments().get(Q1.name());
		assertThat(q1Config).isNotNull();

		assertThat(q1Config.dokumentproduksjonUri()).isNotBlank();
		assertThat(q1Config.dokumenttypeinfoUri()).contains("dokmet-q1");

		assertThat(q1Config.dokprodDS()).isNotNull();
		assertThat(q1Config.dokprodDS().username()).contains("dokprod");
		assertThat(q1Config.dokprodDS().password()).contains("12345678");
		assertThat(q1Config.dokprodDS().jdbcUrl()).contains("jdbc:dokprodds");
	}
}