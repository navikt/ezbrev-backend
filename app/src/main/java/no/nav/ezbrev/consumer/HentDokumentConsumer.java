package no.nav.ezbrev.consumer;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.cxf.CxfTimeoutOutInterceptor;
import no.nav.ezbrev.config.cxf.DokumentproduksjonInfoV1Timeouts;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.config.sts.STSConfig;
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
import no.nav.tjeneste.virksomhet.journal.v3.HentDokumentDokumentIkkeFunnet;
import no.nav.tjeneste.virksomhet.journal.v3.HentDokumentJournalpostIkkeFunnet;
import no.nav.tjeneste.virksomhet.journal.v3.HentDokumentSikkerhetsbegrensning;
import no.nav.tjeneste.virksomhet.journal.v3.JournalV3;
import no.nav.tjeneste.virksomhet.journal.v3.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentResponse;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
@Component
public class HentDokumentConsumer {

	private static final String ENDPOINTURL = "https://dokarkiv-TEMPLATE_ENV.nais.preprod.local/services/journal/v3";

	private final BrevdataRepository brevdataRepository;
	private final DokumentVariantRepository dokumentVariantRepository;
	private final FilinfoRepository filinfoRepository;
	private final DokumentproduksjonInfoV1Timeouts timeouts;
	private final NavAppCertAlias navAppCertAlias;
	private final ServiceuserAlias serviceuserAlias;
	private final STSConfig stsConfig;

	public HentDokumentConsumer(BrevdataRepository brevdataRepository, DokumentVariantRepository dokumentVariantRepository, FilinfoRepository filinfoRepository, DokumentproduksjonInfoV1Timeouts timeouts, NavAppCertAlias navAppCertAlias, ServiceuserAlias serviceuserAlias, STSConfig stsConfig) {
		this.brevdataRepository = brevdataRepository;
		this.dokumentVariantRepository = dokumentVariantRepository;
		this.filinfoRepository = filinfoRepository;
		this.timeouts = timeouts;
		this.navAppCertAlias = navAppCertAlias;
		this.serviceuserAlias = serviceuserAlias;
		this.stsConfig = stsConfig;
	}

	public BestillResponse getDokument(String journalpostId, String dokumentId, String env) throws EzbrevFunctionalIoException {


		JournalV3 journalV3 = getJournalV3(env);

		HentDokumentRequest request = new HentDokumentRequest();
		request.setJournalpostId(journalpostId);
		request.setDokumentId(dokumentId);
		Variantformater variantFormater = new Variantformater();
		variantFormater.setValue("ARKIV"); // PRODUKSJON if redigerbart
		request.setVariantformat(variantFormater);
		HentDokumentResponse response;
		try {
			MDC.put(MDCConstants.MDC_REQUEST_ID,"getDokument");
			log.info(String.format("%s har mottat kall om å hente dokument fra journalV3 med journalpostId=%s, dokumentId=%s og env=%s",
					MDC.get(MDCConstants.MDC_CALL_ID),journalpostId,dokumentId,env));
			response = journalV3.hentDokument(request);

		} catch (HentDokumentDokumentIkkeFunnet | HentDokumentJournalpostIkkeFunnet err) {

			log.warn(String.format("Kunn ikke hente dokument med journalpostId=%s,dokumentId=%s og feilmelding=%s", journalpostId, dokumentId, err.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokumentet med journalId=%s og dokumentId=%s. Kan skyldes at " +
					"brevet ikke er godkjent for redigering", journalpostId, dokumentId),
					err, "Dokument ikke funnet", HttpStatus.BAD_REQUEST);
		} catch (HentDokumentSikkerhetsbegrensning err) {
			log.warn(String.format("Fant ikke dokumentet med journalId=%s, dokumentId=%s og feilmelding=%s", journalpostId, dokumentId, err.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Kunne ikke hente dokumenter med journalId=%s og dokumentId=%s " +
					"på grunn av sikkerhetsbegrensning", journalpostId, dokumentId), err, "Dokument kan ikke hentes", HttpStatus.FORBIDDEN);
		}

		return BestillResponse.builder()
				.dokumentInfoId(dokumentId)
				.journalpostId(journalpostId)
				.document(response.getDokument())
				.build();


	}


	public JournalV3 getJournalV3(String env) {

		String endpointUrl = ENDPOINTURL.replace("TEMPLATE_ENV", env);

		serviceuserAlias.postConstruct();
		navAppCertAlias.postConstruct();
		JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();

		clientFactory.setServiceClass(JournalV3.class);
		clientFactory.setAddress(endpointUrl);
		clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));
		clientFactory.setOutInterceptors(Arrays.asList(new CxfTimeoutOutInterceptor(timeouts.getDefaultReceiveTimeoutms(), timeouts.getOperationsTimeouts())));
		JournalV3 journalV3 = (JournalV3) (clientFactory.create());
		stsConfig.configureSTS(journalV3);
		return journalV3;


	}


	public List<byte[]> getPng(long brevdataId) {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		if (!brevdata.isPresent()) {
			return null;
		}
		Dokumentvariant dokumentvariant = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata.get());
		if (dokumentvariant == null) {
			return null;
		}
		List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);
		if (filInfos == null) {
			return null;
		}
		return filInfos.stream()
				.sorted(Comparator.comparing(FilInfo::getFilnavn))
				.filter(f -> f.getFiltypeKode() == FiltypeKode.PNG)
				.collect(toList())
				.stream()
				.map(FilInfo::getFil)
				.collect(toList());
	}

	public GodkjentPdf getPdf(long brevdataId) throws EzbrevTechnicalException, EzbrevFunctionalException {
		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		Dokumentvariant dokumentvariant = brevdata.map(b->dokumentVariantRepository.findDokumentvariantByBrevdata(b))
				.orElseThrow(()-> new EzbrevFunctionalException(String.format("Fant ikke brev med brevdataId=%s",brevdataId)));
		List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);

		if (Optional.of(filInfos).isPresent()) {
			return GodkjentPdf.builder()
					.pdf(filInfos.stream()
							.filter(f -> f.getFiltypeKode() == FiltypeKode.PDF)
							.map(FilInfo::getFil)
							.collect(toList()).get(0))
					.godkjentAv(filinfoRepository.findOpprettetAv(filInfos.get(0).getFilInfoId()))
					.godkjentDato(filinfoRepository.findOpprettetDato(filInfos.get(0).getFilInfoId()).toString())
					.build();
		} else {
			throw new EzbrevTechnicalException(String.format("%s Finner ikke godkjent PDF med brevdataId=%s, dokumentvariantId=%s.",
					MDC.get(MDCConstants.MDC_CALL_ID),brevdataId,dokumentvariant.getDokumentvariantId()));
		}
	}
}
