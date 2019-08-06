package no.nav.ezbrev.consumer.dokprod;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.dokkat.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentClient;
import no.nav.ezbrev.consumer.metaforce.MetawriteConsumer;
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
import org.apache.commons.codec.digest.Md5Crypt;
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
import javax.xml.ws.soap.SOAPFaultException;
import java.io.IOException;
import java.io.StringReader;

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


	public BestillResponse bestill(String env, Bestill bestill) throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
		MDC.put(MDCConstants.CONSUMER_ID,"bestill");
		if (bestill.isRediger()) {
			if (brevmalIsRedigerbar(bestill.getBrevmal(), env)) {
				ProduserRedigerbartDokumentResponse redigerbartDokumentResponse = bestillRedigertbart(env, bestill);
				log.info(String.format("%s, Redigerbart dokument med dokumenttypeId=%s bestilt. journalpostId=%s, dokumentInfoId=%s", MDC.get(MDCConstants.CONSUMER_ID),bestill
						.getBrevmal(), redigerbartDokumentResponse.getJournalpostId(), redigerbartDokumentResponse.getDokumentId()));
				return BestillResponse.builder()
						.journalpostId(redigerbartDokumentResponse.getJournalpostId())
						.dokumentInfoId(redigerbartDokumentResponse.getDokumentId())
						.metawriteUri(fixURI(redigerbartDokumentResponse.getMetaforceURI(), env))
						.build();
			} else {
				log.warn(String.format("%s feilet, Brevmalen er ikke redigerbar", MDC.get(MDCConstants.CONSUMER_ID)));
				throw new EzbrevFunctionalException(String.format("%s feilet, Brevmalen er ikke redigerbar  %s Kan ikke produsere brev",MDC.get(MDCConstants.CONSUMER_ID),new Exception()), HttpStatus.FORBIDDEN);
			}
		} else {
			JournalPostDokumentInfo journalPostDokumentInfo = produserBrev(bestill, env);
			BestillResponse response = hentConsumerUtil.hentRedigerbartDokument(journalPostDokumentInfo, env);
			log.info(String.format("%s, IkkeRedigerbart dokument bestilt med dokumenttypeId=%s, journalpostId=%s og dokumentInfoId=%s", MDC.get(MDCConstants.CONSUMER_ID),bestill
					.getBrevmal(), response.getJournalpostId(), response.getDokumentInfoId()));
			return response;
		}
	}

	private boolean brevmalIsRedigerbar(String brevmal, String env) throws EzbrevFunctionalException, EzbrevTechnicalException {
		return dokumentkatalogAdmin.getDokumenttypeInfo(brevmal, env).getRedigerbarMalId() != null;
	}

	private boolean brevmalIsVedlegg(String brevmal, String env) throws EzbrevFunctionalException, EzbrevTechnicalException {
		return dokumentkatalogAdmin.getDokumenttypeInfo(brevmal, env).isVedlegg();
	}

	public JournalPostDokumentInfo produserBrev(Bestill bestill, String env) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {

		MDC.put(MDCConstants.CONSUMER_ID,"produserBrev");
		if (brevmalIsRedigerbar(bestill.getBrevmal(), env)) {
			ProduserRedigerbartDokumentResponse redigerbartDokumentResponse = bestillRedigertbart(env, bestill);
			log.info(String.format("%s Produsert redigerbart brev i env=%s med  journalpostId=%s",
					MDC.get(MDCConstants.CONSUMER_ID),env,bestill.getJournalpostId()));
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


	private ProduserIkkeredigerbartDokumentResponse bestillIkkeRedigertbart(String env, Bestill bestill, boolean ferdigstillForsendelse) throws EzbrevFunctionalException, EzbrevTechnicalException {
		ProduserIkkeredigerbartDokumentRequest request = new ProduserIkkeredigerbartDokumentRequest();
		request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson(User.getUser()
				.getDisplayName()), bestill.getBrevmal(), ferdigstillForsendelse));
		MDC.put(MDCConstants.CONSUMER_ID,"bestillIkkeRedigertbart");

		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn(String.format("%s ugyldig XML med feilmelding=%s", MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
			throw new EzbrevFunctionalException(e.getMessage(), e, "Ugyldig XML", HttpStatus.BAD_REQUEST);
		}
		try {
			log.info(String.format("%s har mottat kall til å hente ikke redigebart dokument med journalpostId=%s ",MDC.get(MDCConstants.CONSUMER_ID),bestill.getJournalpostId()));
			return dokprodV3Client.getClient(env).produserIkkeredigerbartDokument(request);
		} catch (ProduserIkkeredigerbartDokumentDokumentErRedigerbart e) {
			log.warn(String.format("%s,Brevmalen er ikke redigerbar og feiltet med journalpostId={} , feilmelding={}" ,MDC.get(MDCConstants.CONSUMER_ID), bestill.getJournalpostId(),e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s, Brevmalen er ikke redigerbar og kan ikke produsere brev. Feilet med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()), HttpStatus.FORBIDDEN);
		} catch (ProduserIkkeredigerbartDokumentDokumentErVedlegg e) {
			log.warn(String.format("%s, Brevmalen er et vedlegg med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID),  e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s, Brevmalen er et vedlegg med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()));
		} catch (ProduserIkkeredigerbartDokumentBrevdataValideringFeilet e) {
			log.warn(String.format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s", e
					.getMessage()), e, HttpStatus.BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn(String.format("%s SOAPFaultException ved kall til Dokprod. Feilmelding:%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s  Dersom feilmmeldingen lyder: Unmarshalling Error: unexpected element " +
					"(uri:\"\", local:\"utledRegisterInfo\")..\" skyldes dette at en gammel versjon av Dokprod som ikke støtter registeroppslag ligger i miljøet du ønsker å teste i. " +
					"Oppgrader Dokprod eller bytt miljø!", MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
		} catch (Exception e) {
			log.warn(String.format("%s, Dokprod feilet med feilmelding:%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s Dokprod feilet med feilmelding:%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()), e,HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	private ProduserRedigerbartDokumentResponse bestillRedigertbart(String env, Bestill bestill) throws EzbrevFunctionalException, EzbrevTechnicalException {
		ProduserRedigerbartDokumentRequest request = new ProduserRedigerbartDokumentRequest();
		request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson(User.getUser()
				.getDisplayName()), bestill.getBrevmal(), true));
		MDC.put(MDCConstants.CONSUMER_ID,"bestillRedigertbart");
		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn(String.format("%, feilet med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s: Ugyldig XML og feilet med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()), e, HttpStatus.BAD_REQUEST);
		}
		try {

			log.info(String.format("%s producert redigerbart dokument fra env:%s med request=%s", MDC.get(MDCConstants.CONSUMER_ID),env,request));
			return dokprodV3Client.getClient(env).produserRedigerbartDokument(request);
		} catch (ProduserRedigerbartDokumentDokumentIkkeRedigerbart e) {
			log.warn(String.format("%s, malen er ikke redigerbar, kan ikke produsere et redigerbart brev med feilmedling=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s, malen er ikke redigerbar, kan ikke produsere et redigerbart brev med feilmedling=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
		} catch (ProduserRedigerbartDokumentDokumentErVedlegg vedleggDok) {
			log.warn(String.format("%s, Dokumentet er et vedlegg feilmelding= %s. Kan ikke produsere redigerbart brev",MDC.get(MDCConstants.CONSUMER_ID), vedleggDok.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s, Dokumentet er et vedlegg feilmelding= %s. Kan ikke produsere redigerbart brev",MDC.get(MDCConstants.CONSUMER_ID), vedleggDok.getMessage()));
		} catch (ProduserRedigerbartDokumentBrevdataValideringFeilet e) {
			log.warn(String.format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s",MDC.get(MDCConstants.CONSUMER_ID), e
					.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s, Validering av brevdata feilet. Sørg for at alle påkrevde attributter er satt. Feilmelding: %s",
					MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()), e, HttpStatus.BAD_REQUEST);
		} catch (SOAPFaultException e) {
			log.warn(String.format("%s, SOAPFaultException ved kall til Dokprod. Feilmelding: %s", MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s SoapFaultException ved kall til Dokprod. Feilmelding: %s " +
					"Dersom feilmmeldingen lyder: Unmarshalling Error: unexpected element (uri:\"\", local:\"utledRegisterInfo\")..\" skyldes dette at en " +
					"gammel versjon av Dokprod som ikke støtter registeroppslag ligger i miljøet du ønsker å teste i. Oppgrader Dokprod eller bytt miljø!", MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
		} catch (Exception e) {
			log.warn(String.format("%s, Dokprod feilet med feilmelding:%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s, Dokprod feilet med feilmelding:%s",MDC.get(MDCConstants.CONSUMER_ID), e.getMessage()), e, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	private JournalPostDokumentInfo prodIkkeRedVedlegg(String env, Bestill bestill) throws EzbrevTechnicalException, EzbrevFunctionalException {
		ProduserIkkeredigerbartVedleggRequest request = new ProduserIkkeredigerbartVedleggRequest();
		request.setDokumentTypeId(bestill.getBrevmal());
		request.setJournalpostId(bestill.getJournalpostId());
		request.setSaksbehandlernavn("Ezbrev Saksbehandler");
		MDC.put(MDCConstants.CONSUMER_ID,"prodIkkeRedVedlegg");
		try {
			request.setBrevdata(createDomElement(bestill.getXml()));
		} catch (IllegalStateException e) {
			log.warn(String.format("%s, Ugyldig XML og feilet med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s, Ugyldig XML og feilet med feilmelding=%s",MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()), e,  HttpStatus.BAD_REQUEST);
		}
		ProduserIkkeredigerbartVedleggResponse ikkeredigerbartVedlegg;
		try {
			ikkeredigerbartVedlegg = dokprodV3Client.getClient(env)
					.produserIkkeredigerbartVedlegg(request);
		} catch (Exception e) {
			log.warn(String.format("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding=%s", e.getMessage()));
			throw new EzbrevTechnicalException(String.format("Kunne ikke produsere ikke redigerbart vedlegg med feilmelding=%s", e.getMessage()));
		}
		return JournalPostDokumentInfo.builder()
				.journalpostId(ikkeredigerbartVedlegg.getJournalpostId())
				.dokumentId(ikkeredigerbartVedlegg.getDokumentId())
				.build();
	}

	public Element createDomElement(String fletteDataXml) {
		DocumentBuilder documentBuilder;
		Document parse;
		MDC.put(MDCConstants.CONSUMER_ID,"createDomElement");

		try {
			documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			parse = documentBuilder.parse(new InputSource(new StringReader(fletteDataXml)));

		} catch (SAXParseException e ) {
			log.warn(String.format("%s Kunne ikke parse XML. Feil i linje %s, kolonne %s. Feilmelding: %s",MDC.get(MDCConstants.CONSUMER_ID), e
					.getLineNumber(), e.getColumnNumber(), e.getMessage()));
			throw new IllegalStateException(String.format("Kunne ikke parse XML. Feil i linje %s, kolonne %s. Feilmelding: %s", e
					.getLineNumber(), e.getColumnNumber(), e.getMessage()));
		} catch (SAXException | ParserConfigurationException | IOException e) {
			log.warn(String.format("%s Kunne ikke parse XML. Feilmelding: %s.", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
			throw new IllegalStateException(String.format("%s Kunne ikke parse XML. Feilmelding: %s.", MDC.get(MDCConstants.CONSUMER_ID),e.getMessage()), e);
		}

		if (parse != null) {
			return parse.getDocumentElement();
		} else {
			throw new IllegalStateException(String.format("%s, Kunne ikke parse XML",MDC.get(MDCConstants.CONSUMER_ID)));
		}
	}

	protected String stringFromClasspath(String resourcename) throws IOException {
		return IOUtils.toString(this.getClass().getClassLoader().getResourceAsStream(resourcename));

	}

	private String fixURI(String uri, String env) {
		uri = uri.replace("\\", "");
		uri = uri.replace("\"", "");
		return String.format("%s ConfigSuffix=%s", uri, env);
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
		person.setIdent("***gammelt_fnr***");
		return person;
	}

}