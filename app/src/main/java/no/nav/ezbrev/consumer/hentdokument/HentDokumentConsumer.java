package no.nav.ezbrev.consumer.hentdokument;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.cxf.JournalV2Config;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.tjeneste.virksomhet.journal.v2.binding.HentDokumentDokumentIkkeFunnet;
import no.nav.tjeneste.virksomhet.journal.v2.binding.HentDokumentSikkerhetsbegrensning;
import no.nav.tjeneste.virksomhet.journal.v2.binding.JournalV2;
import no.nav.tjeneste.virksomhet.journal.v2.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v2.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v2.meldinger.HentDokumentResponse;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;


@Slf4j
@Component
public class HentDokumentConsumer {

	private static final String ENDPOINTURL = "https://wasapp-TEMPLATE_ENV.adeo.no/joark/Journal/v2";

	private final BrevdataRepository brevdataRepository;
	private final DokumentVariantRepository dokumentVariantRepository;
	private final FilinfoRepository filinfoRepository;
	private final JournalV2Config journalV2Config;

	public HentDokumentConsumer(BrevdataRepository brevdataRepository, DokumentVariantRepository dokumentVariantRepository,
								FilinfoRepository filinfoRepository, JournalV2Config journalV2Config) {
		this.brevdataRepository = brevdataRepository;
		this.dokumentVariantRepository = dokumentVariantRepository;
		this.filinfoRepository = filinfoRepository;
		this.journalV2Config = journalV2Config;


	}

	public BestillResponse getDokument(String journalpostId, String dokumentId, String env) throws EzbrevFunctionalIoException {

		JournalV2 journalV2 = journalV2Config.getJournalV2(env);

		HentDokumentRequest request = new HentDokumentRequest();
		request.setJournalpostId(journalpostId);
		request.setDokumentId(dokumentId);
		Variantformater variantFormater = new Variantformater();
		variantFormater.setValue("ARKIV"); // PRODUKSJON if redigerbart
		request.setVariantformat(variantFormater);
		HentDokumentResponse response;
		try {

			response = journalV2.hentDokument(request);
			log.info(String.format("Hentet dokument fra journalV2 med journalpostId=%s, dokumentId=%s og env=%s", journalpostId,dokumentId,env));

		} catch (HentDokumentDokumentIkkeFunnet err) {

			log.warn(String.format("Kunn ikke hente dokument med journalpostId=%s,dokumentId=%s og feilmelding=%s", journalpostId, dokumentId, err.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokumentet med journalId=%s og dokumentId=%s. Kan skyldes at " +
					"brevet ikke er godkjent for redigering", journalpostId, dokumentId), err, HttpStatus.BAD_REQUEST);
		} catch (HentDokumentSikkerhetsbegrensning err) {
			log.warn(String.format("Fant ikke dokumentet med journalId=%s, dokumentId=%s og feilmelding=%s", journalpostId, dokumentId, err.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Kunne ikke hente dokumenter med journalId=%s og dokumentId=%s " +
					"på grunn av sikkerhetsbegrensning feilmelding=%s", err.getMessage(),journalpostId, dokumentId), err, HttpStatus.FORBIDDEN);
		}

		return BestillResponse.builder()
				.dokumentInfoId(dokumentId)
				.journalpostId(journalpostId)
				.document(response.getDokument())
				.build();


	}




}
