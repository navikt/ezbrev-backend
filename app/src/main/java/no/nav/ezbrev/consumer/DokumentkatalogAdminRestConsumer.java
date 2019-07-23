package no.nav.ezbrev.consumer;


import static no.nav.ezbrev.config.cache.CacheConstants.TKAT020_CACHE;
import static no.nav.ezbrev.monitor.MetricUtils.EZBREV_CONSUMER_REQUEST_FUNCTIONAL_COUNTER;
import static no.nav.ezbrev.monitor.MetricUtils.EZBREV_CONSUMER_REQUEST_FUNCTIONAL_EXCEPTION_COUNTER;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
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

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Slf4j
@Component
public class DokumentkatalogAdminRestConsumer {


	private final Map<String, RestTemplate> restTemplateMap;

	private final FasitConsumer fasitConsumer;


	private static final String EXCEPTION_EXPRESSION_STRING = "#{!httpStatus.equals(HttpStatus.NOT_FOUND)}";
	private static final AtomicInteger dokumentKatalogGetDokumenttypeInfoGauge = new AtomicInteger(0);
	private static final AtomicInteger dokumentKatalogGetDokumenttypeInfoExceptionGauge = new AtomicInteger(0);

	public DokumentkatalogAdminRestConsumer(Map<String, RestTemplate> restTemplateMap,
											@Value("${dokumenttypeinfov4.url}") String dokumenttypeInfoV4Url,
											FasitConsumer fasitConsumer, MeterRegistry meterRegistry) {
		this.restTemplateMap = restTemplateMap;
		this.fasitConsumer=fasitConsumer;


		Gauge.builder(EZBREV_CONSUMER_REQUEST_FUNCTIONAL_COUNTER, dokumentKatalogGetDokumenttypeInfoGauge,AtomicInteger::get)
				.tag("beskrivelse","Get Dokumenttype Info")
				.register(meterRegistry);
		Gauge.builder(EZBREV_CONSUMER_REQUEST_FUNCTIONAL_EXCEPTION_COUNTER, dokumentKatalogGetDokumenttypeInfoExceptionGauge,AtomicInteger::get)
				.tag("beskrivelse","Get Dokumenttype Info Exception")
				.register(meterRegistry);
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

		try {
			String dokumenttypeInfoUrl = fasitConsumer.getDokkatRest(env, DokkatVersion.V4);
			DokumentTypeInfoToV4 response = restTemplateMap.get("restTemplate_"+env.charAt(0)).getForObject(dokumenttypeInfoUrl + "/" + dokumenttypeId, DokumentTypeInfoToV4.class);
			dokumentKatalogGetDokumenttypeInfoGauge.incrementAndGet();
			return mapResponse(response);
		} catch (HttpClientErrorException e) {
			dokumentKatalogGetDokumenttypeInfoExceptionGauge.incrementAndGet();
			throw new EzbrevFunctionalException(String.format("TKAT020 feilet med statusKode=%s. Fant ingen dokumenttypeInfo med dokumenttypeId=%s. FeilMelding=%s", e
					.getStatusCode(), dokumenttypeId, e
					.getResponseBodyAsString()), e, "Dokkat - dokumenttypeInfo ikke funnet", e.getStatusCode());
		} catch (HttpServerErrorException e) {
			dokumentKatalogGetDokumenttypeInfoExceptionGauge.incrementAndGet();
			throw new EzbrevTechnicalException(String.format("TKAT020 feilet teknisk med statusKode=%s, feilMelding=%s", e.getStatusCode(), e
					.getResponseBodyAsString()), e, "Dokkat - teknisk feil", e.getStatusCode());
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
