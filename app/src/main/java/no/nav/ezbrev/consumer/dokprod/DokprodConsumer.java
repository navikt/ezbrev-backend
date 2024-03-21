package no.nav.ezbrev.consumer.dokprod;

import jakarta.xml.ws.soap.SOAPFaultException;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokkat.DokumentkatalogAdminRestConsumer;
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
import org.springframework.http.HttpStatus;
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


	private final DokprodV3Client dokprodV3Client;
	private final MetawriteConsumer metawriteConsumer;
	private final DokumentkatalogAdminRestConsumer dokumentkatalogAdmin;
	private final HentDokumentClient hentConsumerUtil;

	public DokprodConsumer(DokprodV3Client dokprodV3Client, MetawriteConsumer metawriteConsumer,
						   DokumentkatalogAdminRestConsumer dokumentkatalogAdmin, HentDokumentClient hentConsumerUtil) {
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
				log.info(format("%s, Redigerbart dokument med dokumenttypeId=%s bestilt. journalpostId=%s, dokumentInfoId=%s", MDC.get(CONSUMER_ID), bestill
						.getBrevmal(), redigerbartDokumentResponse.getJournalpostId(), redigerbartDokumentResponse.getDokumentId()));
				return BestillResponse.builder()
						.journalpostId(redigerbartDokumentResponse.getJournalpostId())
						.dokumentInfoId(redigerbartDokumentResponse.getDokumentId())
						.metawriteUri(fixURI(redigerbartDokumentResponse.getMetaforceURI(), env.name()))
						.build();
			} else {
				log.warn(format("%s feilet, Brevmalen er ikke redigerbar", MDC.get(CONSUMER_ID)));
				throw new EzbrevFunctionalException(format("%s feilet, Brevmalen er ikke redigerbar og Kan ikke produsere brev , med feilstatus =%s",
						MDC.get(CONSUMER_ID), HttpStatus.FORBIDDEN));
			}
		} else {
			JournalPostDokumentInfo journalPostDokumentInfo = produserBrev(bestill, env);
			BestillResponse response = hentConsumerUtil.hentRedigerbartDokument(journalPostDokumentInfo, env);
			log.info(format("%s, IkkeRedigerbart dokument bestilt med dokumenttypeId=%s, journalpostId=%s og dokumentInfoId=%s", MDC.get(CONSUMER_ID), bestill
					.getBrevmal(), response.getJournalpostId(), response.getDokumentInfoId()));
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
			log.info(format("%s Produsert redigerbart brev i env=%s med  journalpostId=%s",
					MDC.get(CONSUMER_ID), env, bestill.getJournalpostId()));
			metawriteConsumer.finalizeMetaforceDocument(env, redigerbartDokumentResponse.getMetaforceURI());
			return JournalPostDokumentInfo.builder().journalpostId(redigerbartDokumentResponse.getJournalpostId())
					.dokumentId(redigerbartDokumentResponse.getDokumentId()).build();
		} else if (brevmalIsVedlegg(bestill.getBrevmal(), env)) {
			ProduserIkkeredigerbartDokumentResponse ikkeredigerbartDokumentResponse = bestillIkkeRedigertbart(env, Bestill.builder()
					.brevmal("000001")
					.xml(stringFromClasspath("tdok001-brevdata-happy.xml"))
					.build(), false);
			bestill.setJournalpostId(ikkeredigerbartDokumentResponse.getJournalpostId());
			return prodIkkeRedVedlegg(env, bestill);
		} else {
			ProduserIkkeredigerbartDokumentResponse ikkeredigerbartDokumentResponse = bestillIkkeRedigertbart(env, bestill, true);
			return JournalPostDokumentInfo.builder().journalpostId(ikkeredigerbartDokumentResponse.getJournalpostId())
					.dokumentId(ikkeredigerbartDokumentResponse.getDokumentId()).build();
		}
	}


	private ProduserIkkeredigerbartDokumentResponse bestillIkkeRedigertbart(Environment env, Bestill bestill, boolean ferdigstillForsendelse)
			throws Exception {
		ProduserIkkeredigerbartDokumentRequest request = new ProduserIkkeredigerbartDokumentRequest();
		request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson(User.getUser()
				.getDisplayName()), bestill.getBrevmal(), ferdigstillForsendelse));
		MDC.put(CONSUMER_ID, "bestillIkkeRedigertbart");

		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn(format("%s ugyldig XML med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevFunctionalException(e.getMessage(), e, "Ugyldig XML", HttpStatus.BAD_REQUEST);
		}
		try {
			log.info(format("%s har mottat kall til å hente ikke redigebart dokument med journalpostId=%s ", MDC.get(CONSUMER_ID), bestill.getJournalpostId()));
			return dokprodV3Client.getClient(env).produserIkkeredigerbartDokument(request);
		} catch (ProduserIkkeredigerbartDokumentDokumentErRedigerbart e) {
			log.warn(format("%s,Brevmalen er ikke redigerbar og feiltet med journalpostId=%s , feilmelding=%s", MDC.get(CONSUMER_ID), bestill.getJournalpostId(), e.getMessage()));
			throw new EzbrevFunctionalException(format("%s, Brevmalen er ikke redigerbar og kan ikke produsere brev. Feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), HttpStatus.FORBIDDEN);
		} catch (ProduserIkkeredigerbartDokumentDokumentErVedlegg e) {
			log.warn(format("%s, Brevmalen er et vedlegg med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s, Brevmalen er et vedlegg med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (ProduserIkkeredigerbartDokumentBrevdataValideringFeilet e) {
			log.warn(format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevFunctionalException(format("Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s", e
					.getMessage()), e, HttpStatus.BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn(format("%s SOAPFaultException ved kall til Dokprod. Feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s  Dersom feilmmeldingen lyder: Unmarshalling Error: unexpected element " +
													  "(uri:\"\", local:\"utledRegisterInfo\")..\"", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (Exception e) {
			log.warn(format("%s, Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()), e, HttpStatus.INTERNAL_SERVER_ERROR);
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
			log.warn(format("%, feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevFunctionalException(format("%s: Ugyldig XML og feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), e, HttpStatus.BAD_REQUEST);
		}
		try {

			log.info(format("%s producert redigerbart dokument fra env:%s med request=%s", MDC.get(CONSUMER_ID), env, request));
			return dokprodV3Client.getClient(env).produserRedigerbartDokument(request);
		} catch (ProduserRedigerbartDokumentDokumentIkkeRedigerbart e) {
			log.warn(format("%s, malen er ikke redigerbar, kan ikke produsere et redigerbart brev med feilmedling=%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s, malen er ikke redigerbar, kan ikke produsere et redigerbart brev med feilmedling=%s", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (ProduserRedigerbartDokumentDokumentErVedlegg vedleggDok) {
			log.warn(format("%s, Dokumentet er et vedlegg feilmelding= %s. Kan ikke produsere redigerbart brev", MDC.get(CONSUMER_ID), vedleggDok.getMessage()));
			throw new EzbrevTechnicalException(format("%s, Dokumentet er et vedlegg feilmelding= %s. Kan ikke produsere redigerbart brev", MDC.get(CONSUMER_ID), vedleggDok.getMessage()));
		} catch (ProduserRedigerbartDokumentBrevdataValideringFeilet e) {
			log.warn(format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s", MDC.get(CONSUMER_ID), e
					.getMessage()));
			throw new EzbrevFunctionalException(format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s",
					MDC.get(CONSUMER_ID), e.getMessage()), e, HttpStatus.BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn(format("%s, SOAPFaultException ved kall til Dokprod. Feilmelding: %s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s ", MDC.get(CONSUMER_ID), e.getMessage()));
		} catch (Exception e) {
			log.warn(format("%s, Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(format("%s, Dokprod feilet med feilmelding:%s", MDC.get(CONSUMER_ID), e.getMessage()), e, HttpStatus.INTERNAL_SERVER_ERROR);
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
			log.warn(format("%s, Ugyldig XML og feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()));
			throw new EzbrevFunctionalException(format("%s, Ugyldig XML og feilet med feilmelding=%s", MDC.get(CONSUMER_ID), e.getMessage()), e, HttpStatus.BAD_REQUEST);
		}
		ProduserIkkeredigerbartVedleggResponse ikkeredigerbartVedlegg;
		try {
			ikkeredigerbartVedlegg = dokprodV3Client.getClient(env)
					.produserIkkeredigerbartVedlegg(request);
		} catch (Exception e) {
			log.warn(format("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding=%s", e.getMessage()));
			throw new EzbrevTechnicalException(format("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding=%s", e.getMessage()));
		}
		return JournalPostDokumentInfo.builder()
				.journalpostId(ikkeredigerbartVedlegg.getJournalpostId())
				.dokumentId(ikkeredigerbartVedlegg.getDokumentId())
				.build();
	}

	public Element createDomElement(String fletteDataXml) throws Exception {
		DocumentBuilder documentBuilder;
		Document parse;
		MDC.put(CONSUMER_ID, "createDomElement");

		try {
			documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			parse = documentBuilder.parse(new InputSource(new StringReader(fletteDataXml)));
		} catch (SAXParseException e) {
			log.warn(format("%s Kunne ikke parse XML. Feil i linje %s, kolonne %s. Feilmelding: %s", MDC.get(CONSUMER_ID), e.getLineNumber(), e.getColumnNumber(), e.getMessage()));

			throw new IllegalStateException(format("Kunne ikke parse XML. Feil i linje %s, kolonne %s. Feilmelding: %s", e.getLineNumber(), e.getColumnNumber(), e.getMessage()));
		} catch (SAXException | ParserConfigurationException e) {
			log.warn(format("%s Kunne ikke parse XML. Feilmelding: %s.", MDC.get(MDC_REQUEST_ID), e.getMessage()));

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
		info.setJournalsakId("1");
		info.setJournalfoerendeEnhet("enhet");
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
		person.setIdent("12345678905");
		return person;
	}

}