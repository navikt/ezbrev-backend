package no.nav.ezbrev.consumer.dokkat;

import lombok.extern.slf4j.Slf4j;
import no.nav.dokmet.api.tkat020.DistribusjonInfoTo;
import no.nav.dokmet.api.tkat020.DokumentProduksjonsInfoTo;
import no.nav.dokmet.api.tkat020.DokumenttypeInfoTo;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.domain.to.DokumenttypeInfoToInternal;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import static java.lang.String.format;
import static no.nav.ezbrev.config.cache.CacheConstants.TKAT020_CACHE;

@Slf4j
@Component
public class DokumentkatalogAdminRestConsumer {

	private static final String EXCEPTION_EXPRESSION_STRING = "#{!httpStatus.equals(HttpStatus.NOT_FOUND)}";

	private final RestTemplate restTemplate;
	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;

	public DokumentkatalogAdminRestConsumer(RestTemplate restTemplate, MultiEnvironmentServiceLookup multiEnvironmentServiceLookup) {
		this.restTemplate = restTemplate;
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
	}

	/**
	 * Bør bare brukes i asynk prosesser
	 * retries: 2s, 10s, 50s, 4.2min, 20.8min, sum = max ventetid = 26min. maxAttempts inkluderer første forsøk
	 *
	 * @param dokumenttypeId
	 * @return DokumenttypeInfoTo
	 */
	@Cacheable(value = TKAT020_CACHE)
	@Retryable(retryFor = EzbrevTechnicalException.class, backoff = @Backoff(delay = 200, multiplier = 2), exceptionExpression = EXCEPTION_EXPRESSION_STRING)
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "getDokumenttypeInfo"}, percentiles = {0.5, 0.95})
	public DokumenttypeInfoToInternal getDokumenttypeInfo(final String dokumenttypeId, Environment env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		try {
			String dokumenttypeInfoUrl = multiEnvironmentServiceLookup.getDokmetRest(env);
			DokumenttypeInfoTo response = restTemplate.getForObject(dokumenttypeInfoUrl + "/" + dokumenttypeId, DokumenttypeInfoTo.class);

			return mapResponse(response);
		} catch (HttpClientErrorException e) {
			throw new EzbrevFunctionalException(format("TKAT020 feilet funksjonelt med statuskode=%s. Fant ingen dokumenttypeInfo med dokumenttypeId=%s. Feilmelding=%s",
					e.getStatusCode(), dokumenttypeId, e.getResponseBodyAsString()), e, "Dokmet - dokumenttypeInfo ikke funnet", e.getStatusCode());
		} catch (HttpServerErrorException e) {
			throw new EzbrevTechnicalException(format("TKAT020 feilet teknisk med statuskode=%s og feilmelding=%s",
					e.getStatusCode(), e.getResponseBodyAsString()), e, "Dokmet - teknisk feil", e.getStatusCode());
		}
	}

	private DokumenttypeInfoToInternal mapResponse(final DokumenttypeInfoTo response) {
		final DokumentProduksjonsInfoTo produksjonsInfoToV4 = response.getDokumentProduksjonsInfo();
		final DistribusjonInfoTo distribusjonInfoTo = produksjonsInfoToV4.getDistribusjonInfo();

		return DokumenttypeInfoToInternal.builder()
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
