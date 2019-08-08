package no.nav.ezbrev.utils;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.security.internal.User;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
	private static final String GODKJENT_AV = "Z1234567";
	private static final Integer ERRORS = 234;
	private static final Integer TEXT_ERROR_COUNT = 222;
	private static final double PERCENTAGE = 99.2;
	private static final String XML_INNHOLD="xmlInnHold";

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


	public static SammenlignReply createSammenlignReply() {

		return SammenlignReply.builder()

				.godkjentAv(GODKJENT_AV)
				.godkjentDato(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE))
				.textErrorCount(TEXT_ERROR_COUNT)
				.build();
	}


}
