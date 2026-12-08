package no.nav.ezbrev.consumer.dokprod;

import jakarta.xml.ws.soap.SOAPFaultException;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokmet.DokumenttypeinfoConsumer;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentClient;
import no.nav.ezbrev.consumer.metaforce.MetawriteConsumer;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.security.internal.User;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserIkkeredigerbartDokumentBrevdataValideringFeilet;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserIkkeredigerbartDokumentDokumentErRedigerbart;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserIkkeredigerbartDokumentDokumentErVedlegg;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserRedigerbartDokumentBrevdataValideringFeilet;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserRedigerbartDokumentDokumentErVedlegg;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.ProduserRedigerbartDokumentDokumentIkkeRedigerbart;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Aktoer;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Dokumentbestillingsinformasjon;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Fagomraader;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Fagsystemer;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Landkoder;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.NorskPostadresse;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Person;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserIkkeredigerbartDokumentRequest;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserIkkeredigerbartDokumentResponse;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserIkkeredigerbartVedleggRequest;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserIkkeredigerbartVedleggResponse;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserRedigerbartDokumentRequest;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.meldinger.ProduserRedigerbartDokumentResponse;
import org.apache.commons.io.IOUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;

import static java.lang.String.format;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static no.nav.ezbrev.config.mdc.MDCConstants.CONSUMER_ID;
import static no.nav.ezbrev.config.mdc.MDCConstants.MDC_REQUEST_ID;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Slf4j
@Component
public class DokprodConsumer {

	//Adresse
	public static final String ADRESSE_LINJE_1 = "Svingen";
	private static final String ADRESSE_LINJE_2 = "Rundtom";
	private static final String ADRESSE_LINJE_3 = "Sirkelen";
	private static final String POSTSTED = "Oslo";
	private static final String LANDKODE = "NO";
	private static final String POSTNUMMER = "0123";

	// Hardkodede verdier for fnr og arkivsak tatt fra et eksempel i databasen
	// aktørid 2811504466967 har arkivsak 190068639
	private static final String DOLLY_BRUKER_FNR = "29477048089";
	// Denne arkivsaken er manuelt opprettet i joark.sak tabellene i miljøet og koblet til DOLLY_BRUKER
	private static final String ARKIVSAK = "190068639";

	private static final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
	private final DokprodV3Client dokprodV3Client;
	private final MetawriteConsumer metawriteConsumer;
	private final DokumenttypeinfoConsumer dokumentkatalogAdmin;
	private final HentDokumentClient hentConsumerUtil;

	static {
		try {
			documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		} catch (ParserConfigurationException e) {
			throw new RuntimeException(e);
		}
	}

	public DokprodConsumer(DokprodV3Client dokprodV3Client,
						   MetawriteConsumer metawriteConsumer,
						   DokumenttypeinfoConsumer dokumentkatalogAdmin,
						   HentDokumentClient hentConsumerUtil) {
		this.dokprodV3Client = dokprodV3Client;
		this.metawriteConsumer = metawriteConsumer;
		this.dokumentkatalogAdmin = dokumentkatalogAdmin;
		this.hentConsumerUtil = hentConsumerUtil;
	}

	public BestillResponse bestill(Environment env, Bestill bestill) throws Exception {
		MDC.put(CONSUMER_ID, "bestill");
		if (bestill.isRediger()) {
			if (brevmalIsRedigerbar(bestill.getBrevmal(), env)) {
				ProduserRedigerbartDokumentResponse redigerbartDokumentResponse = bestillRedigertbart(env, bestill);
				log.info("{}, Redigerbart dokument med dokumenttypeId={} bestilt. journalpostId={}, dokumentInfoId={}",
						MDC.get(CONSUMER_ID), bestill.getBrevmal(), redigerbartDokumentResponse.getJournalpostId(), redigerbartDokumentResponse.getDokumentId());
				return BestillResponse.builder()
						.journalpostId(redigerbartDokumentResponse.getJournalpostId())
						.dokumentInfoId(redigerbartDokumentResponse.getDokumentId())
						.metawriteUri(fixURI(redigerbartDokumentResponse.getMetaforceURI(), env.name()))
						.build();
			} else {
				log.warn("{} feilet siden brevmalen ikke er redigerbar", MDC.get(CONSUMER_ID));
				throw new EzbrevFunctionalException(format("%s feilet. Brevmalen er ikke redigerbar, så brev kan ikke bli produsert med feilstatus=%s",
						MDC.get(CONSUMER_ID), FORBIDDEN));
			}
		} else {
			JournalPostDokumentInfo journalPostDokumentInfo = produserBrev(bestill, env);
			BestillResponse response = hentConsumerUtil.hentRedigerbartDokument(journalPostDokumentInfo, env);
			log.info("{} IkkeRedigerbart dokument bestilt med dokumenttypeId={}, journalpostId={} og dokumentInfoId={}",
					MDC.get(CONSUMER_ID), bestill.getBrevmal(), response.getJournalpostId(), response.getDokumentInfoId());
			return response;
		}
	}

	private boolean brevmalIsRedigerbar(String brevmal, Environment env) throws EzbrevFunctionalException, EzbrevTechnicalException {
		return dokumentkatalogAdmin.getDokumenttypeInfo(brevmal, env).getRedigerbarMalId() != null;
	}

	private boolean brevmalIsVedlegg(String brevmal, Environment env) throws EzbrevFunctionalException, EzbrevTechnicalException {
		return dokumentkatalogAdmin.getDokumenttypeInfo(brevmal, env).isVedlegg();
	}

	public JournalPostDokumentInfo produserBrev(Bestill bestill, Environment env) throws Exception {

		MDC.put(CONSUMER_ID, "produserBrev");
		if (brevmalIsRedigerbar(bestill.getBrevmal(), env)) {
			ProduserRedigerbartDokumentResponse redigerbartDokumentResponse = bestillRedigertbart(env, bestill);
			log.info("{} har produsert redigerbart brev i env={} med  journalpostId={}", MDC.get(CONSUMER_ID), env, bestill.getJournalpostId());

			metawriteConsumer.finalizeMetaforceDocument(env, redigerbartDokumentResponse.getMetaforceURI());

			return JournalPostDokumentInfo.builder()
					.journalpostId(redigerbartDokumentResponse.getJournalpostId())
					.dokumentId(redigerbartDokumentResponse.getDokumentId())
					.build();
		} else if (brevmalIsVedlegg(bestill.getBrevmal(), env)) {
			ProduserIkkeredigerbartDokumentResponse ikkeredigerbartDokumentResponse = bestillIkkeRedigertbart(env, Bestill.builder()
					.brevmal("000001")
					.xml(stringFromClasspath("tdok001-brevdata-happy.xml"))
					.build(), false);
			bestill.setJournalpostId(ikkeredigerbartDokumentResponse.getJournalpostId());
			return prodIkkeRedVedlegg(env, bestill);
		} else {
			ProduserIkkeredigerbartDokumentResponse ikkeredigerbartDokumentResponse = bestillIkkeRedigertbart(env, bestill, true);
			return JournalPostDokumentInfo.builder()
					.journalpostId(ikkeredigerbartDokumentResponse.getJournalpostId())
					.dokumentId(ikkeredigerbartDokumentResponse.getDokumentId())
					.build();
		}
	}

	private ProduserIkkeredigerbartDokumentResponse bestillIkkeRedigertbart(Environment env, Bestill bestill, boolean ferdigstillForsendelse) throws Exception {
		ProduserIkkeredigerbartDokumentRequest request = new ProduserIkkeredigerbartDokumentRequest();
		request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson(User.getUser().getDisplayName()), bestill.getBrevmal(), ferdigstillForsendelse));
		MDC.put(CONSUMER_ID, "bestillIkkeRedigertbart");

		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn("{} ugyldig XML med feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevFunctionalException(e.getMessage(), e, "Ugyldig XML", BAD_REQUEST);
		}
		try {
			log.info("{} har mottatt kall om å hente ikke-redigebart dokument med journalpostId={} ", MDC.get(CONSUMER_ID), bestill.getJournalpostId());
			return dokprodV3Client.getClient(env).produserIkkeredigerbartDokument(request);
		} catch (ProduserIkkeredigerbartDokumentDokumentErRedigerbart e) {
			log.warn("{} feilet siden brevmalen ikke er redigerbar. journalpostId={} og feilmelding={}", MDC.get(CONSUMER_ID), bestill.getJournalpostId(), e.getMessage());
			throw new EzbrevFunctionalException(format("%s, Brevmalen er ikke redigerbar og kan ikke produsere brev. Feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), FORBIDDEN);
		} catch (ProduserIkkeredigerbartDokumentDokumentErVedlegg e) {
			log.warn("{} feilet siden brevmalen er et vedlegg. Feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s, Brevmalen er et vedlegg med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (ProduserIkkeredigerbartDokumentBrevdataValideringFeilet e) {
			log.warn("{} feilet siden validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevFunctionalException(format("Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s", e.getMessage()), e, BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn("{} feilet med SoapFaultException ved kall til Dokprod. Feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s  Dersom feilmmeldingen lyder: Unmarshalling Error: unexpected element " +
													  "(uri:\"\", local:\"utledRegisterInfo\")..\"", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (Exception e) {
			log.warn("{}, Dokprod feilet med feilmelding:{}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()), e, INTERNAL_SERVER_ERROR);
		}
	}

	private ProduserRedigerbartDokumentResponse bestillRedigertbart(Environment env, Bestill bestill) throws Exception {
		ProduserRedigerbartDokumentRequest request = new ProduserRedigerbartDokumentRequest();
		request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson(User.getUser()
				.getDisplayName()), bestill.getBrevmal(), true));
		MDC.put(CONSUMER_ID, "bestillRedigertbart");

		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn("{}, feilet med feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevFunctionalException(format("%s: Ugyldig XML og feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), e, BAD_REQUEST);
		}

		try {
			log.info("{} har produsert redigerbart dokument i env={} med request={}", MDC.get(CONSUMER_ID), env, request);
			return dokprodV3Client.getClient(env).produserRedigerbartDokument(request);
		} catch (ProduserRedigerbartDokumentDokumentIkkeRedigerbart e) {
			log.warn("{} feilet fordi malen ikke er redigerbar. Kan ikke produsere et redigerbart brev med feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s, malen er ikke redigerbar, kan ikke produsere et redigerbart brev med feilmedling=%s", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (ProduserRedigerbartDokumentDokumentErVedlegg vedleggDok) {
			log.warn("{} feilet fordi dokumentet er et vedlegg. Kan ikke produsere redigerbart brev. Feilmelding={}", MDC.get(CONSUMER_ID), vedleggDok.getMessage());
			throw new EzbrevTechnicalException(format("%s, Dokumentet er et vedlegg feilmelding= %s. Kan ikke produsere redigerbart brev", MDC.get(CONSUMER_ID), vedleggDok.getMessage()));
		} catch (ProduserRedigerbartDokumentBrevdataValideringFeilet e) {
			log.warn("{} feilet fordi validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevFunctionalException(format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s",
					MDC.get(CONSUMER_ID), e.getMessage()), e, BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn("{} feilet med SOAPFaultException ved kall til Dokprod. Feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s ", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (Exception e) {
			log.warn("{} feilet mot Dokprod med feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevTechnicalException(format("%s, Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()), e, INTERNAL_SERVER_ERROR);
		}
	}

	private JournalPostDokumentInfo prodIkkeRedVedlegg(Environment env, Bestill bestill) throws Exception {
		ProduserIkkeredigerbartVedleggRequest request = new ProduserIkkeredigerbartVedleggRequest();
		request.setDokumentTypeId(bestill.getBrevmal());
		request.setJournalpostId(bestill.getJournalpostId());
		request.setSaksbehandlernavn("Ezbrev Saksbehandler");
		MDC.put(CONSUMER_ID, "prodIkkeRedVedlegg");

		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn("{} feilet grunnet ugyldig XML med feilmelding={}", MDC.get(CONSUMER_ID), e.getMessage());
			throw new EzbrevFunctionalException(format("%s, Ugyldig XML og feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), e, BAD_REQUEST);
		}

		ProduserIkkeredigerbartVedleggResponse ikkeredigerbartVedlegg;
		try {
			ikkeredigerbartVedlegg = dokprodV3Client.getClient(env).produserIkkeredigerbartVedlegg(request);
		} catch (Exception e) {
			log.warn("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding={}", e.getMessage());
			throw new EzbrevTechnicalException(format("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding=%s", e.getMessage()));
		}
		return JournalPostDokumentInfo.builder()
				.journalpostId(ikkeredigerbartVedlegg.getJournalpostId())
				.dokumentId(ikkeredigerbartVedlegg.getDokumentId())
				.build();
	}

	public static Element createDomElement(String fletteDataXml) throws Exception {
		Document parse;
		MDC.put(CONSUMER_ID, "createDomElement");

		try {
			DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();

			parse = builder.parse(new InputSource(new StringReader(fletteDataXml)));
		} catch (SAXParseException e) {
			log.warn("{} kunne ikke parse XML. Feil i linje={} og kolonne={}. Feilmelding={}", MDC.get(CONSUMER_ID), e.getLineNumber(), e.getColumnNumber(), e.getMessage());

			throw new IllegalStateException(format("Kunne ikke parse XML. Feil i linje %s, kolonne %s. Feilmelding: %s", e.getLineNumber(), e.getColumnNumber(), e.getMessage()));
		} catch (SAXException | ParserConfigurationException e) {
			log.warn("{} kunne ikke parse XML. Feilmelding={}.", MDC.get(MDC_REQUEST_ID), e.getMessage());

			throw new IllegalStateException(format("%s Kunne ikke parse XML. Feilmelding: %s.", MDC.get(CONSUMER_ID), e.getMessage()), e);
		}

		if (parse != null) {
			return parse.getDocumentElement();
		} else {
			throw new IllegalStateException(format("%s, Kunne ikke parse XML", MDC.get(CONSUMER_ID)));
		}
	}

	protected String stringFromClasspath(String resourcename) throws IOException {
		return IOUtils.toString((requireNonNull(this.getClass().getClassLoader().getResourceAsStream(resourcename))), UTF_8);
	}

	private String fixURI(String uri, String env) {
		uri = uri.replace("\\", "");
		uri = uri.replace("\"", "");
		return format("%s ConfigSuffix=%s", uri, env);
	}

	private static Dokumentbestillingsinformasjon createBestillingsInformasjon(Aktoer aktoer, String dokumentTypeId, boolean ferdigstillForsendelse) {
		Dokumentbestillingsinformasjon info = new Dokumentbestillingsinformasjon();
		Fagsystemer bestillendeFagsystem = createFagsystemer("FS22");

		info.setFerdigstillForsendelse(ferdigstillForsendelse);
		info.setDokumenttypeId(dokumentTypeId);
		info.setBestillendeFagsystem(bestillendeFagsystem);
		info.setSakstilhoerendeFagsystem(bestillendeFagsystem);
		info.setDokumenttilhoerendeFagomraade(createFagomraader("FOR"));
		info.setMottaker(aktoer);
		info.setBruker(aktoer);
		info.setAdresse(createNorskPostaddresse());
		info.setJournalsakId(ARKIVSAK);
		info.setJournalfoerendeEnhet("9999");
		info.setSaksbehandlernavn("Saksbehandler");

		return info;
	}

	private static NorskPostadresse createNorskPostaddresse() {
		NorskPostadresse adresse = new NorskPostadresse();
		adresse.setAdresselinje1(ADRESSE_LINJE_1);
		adresse.setAdresselinje2(ADRESSE_LINJE_2);
		adresse.setAdresselinje3(ADRESSE_LINJE_3);
		adresse.setPoststed(POSTSTED);
		adresse.setPostnummer(POSTNUMMER);

		Landkoder landkoder = new Landkoder();
		landkoder.setValue(LANDKODE);
		adresse.setLand(landkoder);
		return adresse;
	}

	private static Fagsystemer createFagsystemer(String value) {
		Fagsystemer fagsystemer = new Fagsystemer();
		fagsystemer.setValue(value);
		return fagsystemer;
	}

	private static Fagomraader createFagomraader(String value) {
		Fagomraader fagomraader = new Fagomraader();
		fagomraader.setValue(value);
		return fagomraader;
	}

	private static Person createPerson(String name) {
		Person person = new Person();
		person.setNavn(name);
		person.setIdent(DOLLY_BRUKER_FNR);
		return person;
	}

}