package no.nav.ezbrev.consumer.dokmet;

import lombok.extern.slf4j.Slf4j;
import no.nav.dokmet.api.tkat020.DistribusjonInfoTo;
import no.nav.dokmet.api.tkat020.DokumentProduksjonsInfoTo;
import no.nav.dokmet.api.tkat020.DokumenttypeInfoTo;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.domain.to.DokumenttypeInfoToInternal;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import static java.lang.String.format;
import static no.nav.ezbrev.config.cache.CacheConfig.TKAT020_CACHE;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@Component
public class DokumenttypeinfoConsumer {

	private final RestClient restClient;
	private final MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;

	public DokumenttypeinfoConsumer(RestClient restClient,
	                                MultiEnvironmentServiceLookup multiEnvironmentServiceLookup) {
		this.restClient = restClient.mutate()
				.defaultHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
				.build();
		this.multiEnvironmentServiceLookup = multiEnvironmentServiceLookup;
	}

	@Cacheable(value = TKAT020_CACHE)
	@Retryable(includes = EzbrevTechnicalException.class)
	public DokumenttypeInfoToInternal getDokumenttypeInfo(String dokumenttypeId, Environment env) throws EzbrevTechnicalException, EzbrevFunctionalException {
		try {
			String dokumenttypeInfoUrl = multiEnvironmentServiceLookup.getDokmetRest(env);

			DokumenttypeInfoTo response = restClient.get()
					.uri(dokumenttypeInfoUrl + "/" + dokumenttypeId)
					.retrieve()
					.body(DokumenttypeInfoTo.class);

			return mapResponse(response);
		} catch (HttpClientErrorException e) {
			throw new EzbrevFunctionalException(format("TKAT020 feilet funksjonelt med statuskode=%s. Fant ingen dokumenttypeInfo med dokumenttypeId=%s. Feilmelding=%s",
					e.getStatusCode(), dokumenttypeId, e.getResponseBodyAsString()), e, "Dokmet - dokumenttypeInfo ikke funnet", e.getStatusCode());
		} catch (HttpServerErrorException e) {
			throw new EzbrevTechnicalException(format("TKAT020 feilet teknisk med statuskode=%s og feilmelding=%s",
					e.getStatusCode(), e.getResponseBodyAsString()), e, "Dokmet - teknisk feil", e.getStatusCode());
		}
	}

	private DokumenttypeInfoToInternal mapResponse(DokumenttypeInfoTo response) {
		DokumentProduksjonsInfoTo dokumentProduksjonsInfoTo = response.getDokumentProduksjonsInfo();
		DistribusjonInfoTo distribusjonInfoTo = dokumentProduksjonsInfoTo.getDistribusjonInfo();

		return DokumenttypeInfoToInternal.builder()
				.dokumenttypeId(response.getDokumenttypeId())
				.dokumentTittel(response.getDokumentTittel())
				.vedlegg(dokumentProduksjonsInfoTo.getVedlegg())
				.arkivSystem(response.getArkivSystem())
				.ikkeRedigerbarMalId(dokumentProduksjonsInfoTo.getIkkeRedigerbarMalId())
				.redigerbarMalId(dokumentProduksjonsInfoTo.getRedigerbarMalId())
				.malLogikkFil(dokumentProduksjonsInfoTo.getMalLogikkFil())
				.malXsdReferanse(dokumentProduksjonsInfoTo.getMalXsdReferanse())
				.dokumentKategori(response.getDokumentKategori())
				.sensitivt(response.getSensitivt())
				.predefinertDistKanal(distribusjonInfoTo.getPredefinertDistKanal())
				.portoklasse(distribusjonInfoTo.getPortoklasse())
				.sikkerhetsnivaa(distribusjonInfoTo.getSikkerhetsnivaa())
				.build();
	}

}
