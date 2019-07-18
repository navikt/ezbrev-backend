package no.nav.ezbrev.consumer;


import static no.nav.ezbrev.config.cache.CacheConstants.TKAT020_CACHE;
import static no.nav.ezbrev.prometheus.PrometheusMetrics.requestLatency;

import io.prometheus.client.Histogram;
import lombok.extern.slf4j.Slf4j;
import no.nav.dokkat.api.tkat020.DistribusjonInfoTo;
import no.nav.dokkat.api.tkat020.v4.DokumentProduksjonsInfoToV4;
import no.nav.dokkat.api.tkat020.v4.DokumentTypeInfoToV4;
import no.nav.ezbrev.domain.to.DokumenttypeInfoTo;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.util.Map;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Slf4j
@Component
public class DokumentkatalogAdminRestConsumer {

	private final Map<String, RestTemplate> restTemplateMap;

	private final FasitConsumer fasitConsumer;

	private static final String EXCEPTION_EXPRESSION_STRING = "#{!httpStatus.equals(HttpStatus.NOT_FOUND)}";

	public DokumentkatalogAdminRestConsumer(Map<String, RestTemplate> restTemplateMap,
											@Value("${dokumenttypeinfov4.url}") String dokumenttypeInfoV4Url,
											FasitConsumer fasitConsumer) {
		this.restTemplateMap = restTemplateMap;
		this.fasitConsumer=fasitConsumer;
	}

	/**
	 * Bør bare brukes i asynk prosesser
	 * retries: 2s, 10s, 50s, 4.2min, 20.8min, sum = max ventetid = 26min. maxAttempts inkluderer første forsøk
	 *
	 * @param dokumenttypeId
	 * @return DokumenttypeInfoTo
	 */
	@Cacheable(value = TKAT020_CACHE)
	@Retryable(include = EzbrevTechnicalException.class, maxAttempts = 3, backoff = @Backoff(delay = 200, multiplier = 2), exceptionExpression = EXCEPTION_EXPRESSION_STRING)
	@Monitor(value="ezbrev_consumer_request",extraTags = {"consumer","DOKKAT","process_code","getDokumenttypeInfo"},percentiles = {0.5,0.95})
	public DokumenttypeInfoTo getDokumenttypeInfo(final String dokumenttypeId, String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		Histogram.Timer requestTimer = requestLatency.labels("", "", "Dokkat::TKAT020:getDokumentTypeInfo")
				.startTimer();
		try {
			String dokumenttypeInfoUrl = fasitConsumer.getDokkatRest(env, DokkatVersion.V4);
			DokumentTypeInfoToV4 response = restTemplateMap.get("restTemplate_"+env.charAt(0)).getForObject(dokumenttypeInfoUrl + "/" + dokumenttypeId, DokumentTypeInfoToV4.class);
			return mapResponse(response);
		} catch (HttpClientErrorException e) {
			throw new EzbrevFunctionalException(String.format("TKAT020 feilet med statusKode=%s. Fant ingen dokumenttypeInfo med dokumenttypeId=%s. FeilMelding=%s", e
					.getStatusCode(), dokumenttypeId, e
					.getResponseBodyAsString()), e, "Dokkat - dokumenttypeInfo ikke funnet", e.getStatusCode());
		} catch (HttpServerErrorException e) {
			throw new EzbrevTechnicalException(String.format("TKAT020 feilet teknisk med statusKode=%s, feilMelding=%s", e.getStatusCode(), e
					.getResponseBodyAsString()), e, "Dokkat - teknisk feil", e.getStatusCode());
		} finally {
			requestTimer.observeDuration();
		}
	}

	private DokumenttypeInfoTo mapResponse(final DokumentTypeInfoToV4 response) {
		final DokumentProduksjonsInfoToV4 produksjonsInfoToV4 = response.getDokumentProduksjonsInfo();
		final DistribusjonInfoTo distribusjonInfoTo = produksjonsInfoToV4.getDistribusjonInfo();

		return DokumenttypeInfoTo.builder()
				.dokumenttypeId(response.getDokumenttypeId())
				.dokumentTittel(response.getDokumentTittel())
				.vedlegg(produksjonsInfoToV4.getVedlegg())
				.arkivSystem(response.getArkivSystem())
				.ikkeRedigerbarMalId(produksjonsInfoToV4.getIkkeRedigerbarMalId())
				.redigerbarMalId(produksjonsInfoToV4.getRedigerbarMalId())
				.malLogikkFil(produksjonsInfoToV4.getMalLogikkFil())
				.malXsdReferanse(produksjonsInfoToV4.getMalXsdReferanse())
				.dokumentKategori(response.getDokumentKategori())
				.sensitivt(response.getSensitivt())
				.predefinertDistKanal(distribusjonInfoTo.getPredefinertDistKanal())
				.portoklasse(distribusjonInfoTo.getPortoklasse())
				.sikkerhetsnivaa(distribusjonInfoTo.getSikkerhetsnivaa())
				.build();
	}

}
