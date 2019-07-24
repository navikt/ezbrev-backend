package no.nav.ezbrev.utils;

import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.security.internal.User;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Aktoer;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Dokumentbestillingsinformasjon;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v3.informasjon.Fagsystemer;
import org.slf4j.MDC;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class TestEzBrevDataUtil {

	public static final Long BREVDATA_ID = 35248L;
	public static final Long DOKUMENTMAL_ID = 11018L;
	public static final Long BREVPAKKE_ID = 528L;
	public static final String DOKUMENTTYPE_ID = "";
	public static final String DOKUMENT_INFO_ID = "11111";
	public static final String JOURNALPOST_ID = "22222";
	public static final Long FILINFO_ID = 182339L;
	public static final Long DOKUMENTVARIANT_ID = 31147l;
	public static final String MAL_ID = "638be904-54df-42f3-abe5-0311ea0f90e8";
	public static final String USER_ID = "Z1234567";
	public static final String GODKJENT_MILJOE = "q";
	public static final String BESKRIVELSE = "Foreldrepengebrev 4.0.90 000085 NB";
	public static final String TITLE = "Vedtak om avslag på foreldrepenger";
	private static final String GODKJENT_AV= "Z1234567";
	private static final Integer ERRORS = 234;
	private static final Integer TEXT_ERROR_COUNT = 222;
	private static final double PERCENTAGE =99.2;

	public static Bestill createBestill() {
		return Bestill.builder()
				.brevmal("brevmal")
				.xml(XML_INNHOLD)
				.rediger(true)
				.utledRegisterInfo(true)
				.journalpostId(JOURNALPOST_ID)
				.build();
	}

	public static BestillResponse createBestillResponse() throws IOException {

		return BestillResponse.builder()
				.journalpostId(JOURNALPOST_ID)
				.dokumentInfoId(DOKUMENT_INFO_ID)
				.document("test_document.pdf".getBytes())
				.metawriteUri("http://metaforce.no")
				.mimetype("none")
				.build();
	}

	public static Godkjenn createGodkjenn() {

		return Godkjenn.builder()
				.brevdataId(BREVDATA_ID)
				.journalpostId(JOURNALPOST_ID)
				.dokumentInfoId(DOKUMENT_INFO_ID)
				.env(GODKJENT_MILJOE)
				.pngPages(Arrays.asList("test_document.pdf".getBytes()))
				.pdf("test_document.pdf".getBytes())
				.beskrivelse(BESKRIVELSE)
				.build();
	}

	public static Brevdata createBrevData() {
		return Brevdata.builder()
				.brevdataId(BREVDATA_ID)
				.dokumentmal(createDokumentmal())
				.beskrivelse(BESKRIVELSE)
				.xmlInnhold(XML_INNHOLD)
				.build();
	}

	public static Dokumentmal createDokumentmal() {
		return Dokumentmal.builder()
				.dokumentmalId(DOKUMENTMAL_ID)
				.malId(MAL_ID)
				.redigerbar(true)
				.tittel(TITLE)
				.brevpakke(createBrevPakke())
				.build();
	}

	public static Brevpakke createBrevPakke() {
		return Brevpakke.builder()
				.brevpakkeId(BREVPAKKE_ID)
				.navn("Foreldrepenger")
				.build();
	}

	public static Dokumentvariant createDokumentVariant() {

		return Dokumentvariant.builder()
				.dokumentvariantId(DOKUMENTVARIANT_ID)
				.godkjentMiljoe(GODKJENT_MILJOE)
				.godkjentDato(LocalDateTime.now())
				.brevdata(createBrevData())
				.beskrivelse(BESKRIVELSE)
				.dokumentmal(createDokumentmal())
				.build();

	}

	public static FilInfo.FilInfoBuilder createFilinfo() {

		return FilInfo.builder()
				.filInfoId(FILINFO_ID)
				.filnavn("test_document")
				.dokumentvariant(createDokumentVariant())
				.fil("test_document.pdf".getBytes());
	}

	public static User createUser() {

		Set<String> roles = new HashSet<>();

		return new User("Ana Mairt", "ZS12345", null);
	}


	public static SammenlignReply createSammenlignReply(){

		return SammenlignReply.builder()
				.sider(Arrays.asList("page1".getBytes(),"page2".getBytes()))
				.unifiedDiff(Arrays.asList("unifiedDiff1","unifiedDiff2"))
				.godkjentAv(GODKJENT_AV)
				.godkjentDato(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE))
				.errors(ERRORS)
				.textErrorCount(TEXT_ERROR_COUNT)
				.percentage(PERCENTAGE)
				.build();
	}


	public static final String XML_INNHOLD = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
			"<brevdata>\n" +
			"\t<felles>\n" +
			"\t\t<spraakkode>NB</spraakkode>\n" +
			"\t\t<fagsaksnummer>1911111142</fagsaksnummer>\n" +
			"\t\t<signerendeSaksbehandler>\n" +
			"\t\t\t<signerendeSaksbehandlerNavn>Liam Samuelsen</signerendeSaksbehandlerNavn>\n" +
			"\t\t</signerendeSaksbehandler>\n" +
			"\t\t<automatiskBehandlet>false</automatiskBehandlet>\n" +
			"\t\t<sakspart>\n" +
			"\t\t\t<sakspartId>***gammelt_fnr***</sakspartId>\n" +
			"\t\t\t<sakspartTypeKode>PERSON</sakspartTypeKode>\n" +
			"\t\t\t<sakspartNavn>Diana Prince</sakspartNavn>\n" +
			"\t\t</sakspart>\n" +
			"\t\t<signerendeBeslutter>\n" +
			"\t\t\t<signerendeBeslutterNavn>Clark Kent</signerendeBeslutterNavn>\n" +
			"\t\t\t<geografiskEnhet>NAV Sentrum i bygda</geografiskEnhet>\n" +
			"\t\t</signerendeBeslutter>\n" +
			"\t\t<mottaker>\n" +
			"\t\t\t<mottakerId>***gammelt_fnr***</mottakerId>\n" +
			"\t\t\t<mottakerTypeKode>PERSON</mottakerTypeKode>\n" +
			"\t\t\t<mottakerNavn>Lois Lane</mottakerNavn>\n" +
			"\t\t\t<mottakerAdresse>\n" +
			"\t\t\t\t<adresselinje1>Testveien 42</adresselinje1>\n" +
			"\t\t\t\t<adresselinje2>Oslo</adresselinje2>\n" +
			"\t\t\t\t<adresselinje3></adresselinje3>\n" +
			"\t\t\t\t<postNr>1337</postNr>\n" +
			"\t\t\t\t<poststed>SANDVIKA</poststed>\n" +
			"\t\t\t\t<land>Norge</land>\n" +
			"\t\t\t</mottakerAdresse>\n" +
			"\t\t</mottaker>\n" +
			"\t\t<navnAvsenderEnhet>Foreldrepenger Inc</navnAvsenderEnhet>\n" +
			"\t\t<nummerAvsenderEnhet>26</nummerAvsenderEnhet>\n" +
			"\t\t<kontaktInformasjon>\n" +
			"\t\t\t<kontaktTelefonnummer>55 55 33 33</kontaktTelefonnummer>\n" +
			"\t\t\t<returadresse>\n" +
			"\t\t\t\t<navEnhetsNavn>Foreldrepenger Inc</navEnhetsNavn>\n" +
			"\t\t\t\t<adresselinje>Postboks 6944 St.Olavs plass</adresselinje>\n" +
			"\t\t\t\t<postNr>0130</postNr>\n" +
			"\t\t\t\t<poststed>OSLO</poststed>\n" +
			"\t\t\t</returadresse>\n" +
			"\t\t\t<postadresse>\n" +
			"\t\t\t\t<navEnhetsNavn>Foreldrepenger Inc</navEnhetsNavn>\n" +
			"\t\t\t\t<adresselinje>Postboks 6944 St.Olavs plass</adresselinje>\n" +
			"\t\t\t\t<postNr>0130</postNr>\n" +
			"\t\t\t\t<poststed>OSLO</poststed>\n" +
			"\t\t\t</postadresse>\n" +
			"\t\t</kontaktInformasjon>\n" +
			"\t\t<dokumentDato>2017-03-20</dokumentDato>\n" +
			"\t</felles>\n" +
			"\t<fag>\n" +
			"\t\t<behandlingsType>SØKNAD</behandlingsType>\n" +
			"\t\t<sokersNavn>Eilert Eilertsen</sokersNavn>\n" +
			"\t\t<personstatus>ANNET</personstatus>\n" +
			"\t\t<relasjonskode>MEDMOR</relasjonskode>\n" +
			"\t\t<opphorDato>2018-03-20</opphorDato>\n" +
			"\t\t<gjelderFoedsel>true</gjelderFoedsel>\n" +
			"\t\t<antallBarn>12</antallBarn>\n" +
			"\t\t<halvG>54134</halvG>\n" +
			"\t\t<antallAarsaker>2</antallAarsaker>\n" +
			"\t\t<aarsakListe>\n" +
			"\t\t\t<avslagsAarsak>\n" +
			"\t\t\t\t<avslagsAarsakKode>4051</avslagsAarsakKode>\n" +
			"\t\t\t</avslagsAarsak>\n" +
			"\t\t</aarsakListe>\n" +
			"\t\t<klageFristUker>12</klageFristUker>\n" +
			"\t\t<lovhjemmelForAvslag>14-2</lovhjemmelForAvslag>\n" +
			"\t</fag>\n" +
			"</brevdata>";
}
