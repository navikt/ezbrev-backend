package no.nav.ezbrev.consumer.hentdokument;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.reactive.function.client.ServerOAuth2AuthorizedClientExchangeFilterFunction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

import static java.lang.String.format;
import static no.nav.ezbrev.config.oidc.AzureProperties.getOAuth2AuthorizeRequestForAzure;
import static no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup.getRegistrationIdForEnv;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Component
@Slf4j
public class SafHentDokumentConsumer implements HentDokumentConsumer {

	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;
	private final ReactiveOAuth2AuthorizedClientManager reactiveOAuth2AuthorizedClientManager;
	private final WebClient webClient;
	private final EnumMap<Environment, Boolean> safFailed = new EnumMap<>(Environment.class);

	public SafHentDokumentConsumer(MultiEnvironmentServiceLookup multiEnvironmentServiceLookup,
								   ReactiveOAuth2AuthorizedClientManager oAuth2AuthorizedClientManager,
								   WebClient webClient) {
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
		this.reactiveOAuth2AuthorizedClientManager = oAuth2AuthorizedClientManager;
		this.webClient = webClient;
	}

	@Override
	public BestillResponse getDokument(String journalpostId, String dokumentInfoId, Environment environment) throws EzbrevFunctionalException {
		// Dette er samme funksjonalitet som det som var med journal V2 - i en kommentar i den gamle consumeren
		// står det at det skal være varianformat=PRODUKSJON for redigerbart dokument, men det ble ikke implementert tidligere.
		return getDokument(journalpostId, dokumentInfoId, "ARKIV", environment);
	}

	public BestillResponse getDokument(String journalpostId, String dokumentInfoId, String variantFormat, Environment environment) throws EzbrevFunctionalException {
		try {
			byte[] dokument = webClient.get()
					.uri(multiEnvironmentServiceLookup.getSafUri(environment) + "/hentdokument/{journalpostId}/{dokumentInfoId}/{variantFormat}",
							journalpostId, dokumentInfoId, variantFormat)
					.attributes(getOAuth2AuthorizedClient(environment))
					.retrieve()
					.bodyToMono(byte[].class)
					.doOnError(handleError(journalpostId, dokumentInfoId))
					.block();
			safFailed.put(environment, false);

			return mapResponse(dokument, journalpostId, dokumentInfoId);
		} catch (SafException e) {
			safFailed.put(environment, true);
			throw new EzbrevFunctionalException(e.getMessage(), e.getCause(), e.getHttpStatus());
		}
	}

	private BestillResponse mapResponse(byte[] dokument, String journalpostId, String dokumentInfoId) {
		return BestillResponse.builder()
				.document(dokument)
				.journalpostId(journalpostId)
				.dokumentInfoId(dokumentInfoId)
				.build();
	}

	private Consumer<Throwable> handleError(String journalpostId, String dokumentInfoId) {
		return error -> {
			if (error instanceof WebClientResponseException errorResponse && errorResponse.getStatusCode().value() == 404) {
				log.warn("Fant ikke dokumentet med journalId={}, dokumentId={} og feilmelding={}", journalpostId, dokumentInfoId, error.getMessage());
				throw new SafException(format(
						"Fant ikke dokumentet med journalId=%s og dokumentId=%s. Kan skyldes at brevet ikke er godkjent for redigering",
						journalpostId, dokumentInfoId),
						errorResponse, BAD_REQUEST);
			} else if (error instanceof WebClientResponseException errorResponse && errorResponse.getStatusCode().value() == 403) {
				log.warn("Kunne ikke hente dokument med journalpostId={},dokumentId={} og feilmelding={}", journalpostId, dokumentInfoId, errorResponse.getMessage());
				throw new SafException(format("Kunne ikke hente dokumenter med journalId=%s og dokumentId=%s på grunn av sikkerhetsbegrensning. Feilmelding=%s",
						errorResponse.getMessage(), journalpostId, dokumentInfoId), errorResponse, FORBIDDEN);
			} else {
				log.error("Kall mot saf feilet teknisk ved henting av dokument med journalpostId={}, dokumentInfoId={}, feilmelding={}", journalpostId, dokumentInfoId, error.getMessage());
				throw new SafException(format("Kall mot saf feilet teknisk ved henting av dokument med journalpostId=%s, dokumentInfoId=%s, feilmelding=%s",
						journalpostId, dokumentInfoId, error.getMessage()), error, BAD_GATEWAY);
			}
		};
	}

	private Consumer<Map<String, Object>> getOAuth2AuthorizedClient(Environment environment) {
		Mono<OAuth2AuthorizedClient> clientMono = reactiveOAuth2AuthorizedClientManager.authorize(
				getOAuth2AuthorizeRequestForAzure(getRegistrationIdForEnv(environment)));
		return ServerOAuth2AuthorizedClientExchangeFilterFunction.oauth2AuthorizedClient(clientMono.block());
	}

	public void lastSafStatusForEnv(Environment environment) throws EzbrevFunctionalException {
		if (safFailed.getOrDefault(environment, false)) {
			throw new EzbrevFunctionalException("previous call to saf failed");
		}
	}

	public static class SafException extends RuntimeException {
		private final HttpStatus httpStatus;

		SafException(String s, Throwable e, HttpStatus httpStatus) {
			super(s, e);
			this.httpStatus = httpStatus;
		}

		public HttpStatus getHttpStatus() {
			return httpStatus;
		}
	}
}
