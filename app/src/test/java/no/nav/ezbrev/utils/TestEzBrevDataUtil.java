package no.nav.ezbrev.utils;

import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Godkjenn;

import java.time.LocalDateTime;
import java.util.Arrays;

public class TestEzBrevDataUtil {

	public static final Long BREVDATA_ID = 35200L;
	public static final Long DOKUMENTMAL_ID = 11887L;
	public static final Long BREVPAKKE_ID = 554L;
	public static final String DOKUMENTTYPE_ID ="";
	public static final String DOKUMENT_INFO_ID = "11111";
	public static final String JOURNALPOST_ID = "22222";
	public static final Long FILINFO_ID = 182339L;
	public static final Long DOKUMENTVARIANT_ID=31028l;
	public static final String MAL_ID ="93546f46-3989-4bac-990b-236f7651c12c";
	public static final String GODKJENT_AV ="Maria Ariam Stein";
	public static final String GODKJENT_MILJOE="q";
	public static final String BESKRIVELSE ="PROD-8504 - Foreldrepengebrev 4.0.102";
	public static final String TITLE ="Innvilgelse yrkesaktiv";
	private static final String files = "jlsagjslgjslgjsdlgk";
	public static final byte[] FIL = files.getBytes();


	public static Godkjenn createGodkjenn() {

		return Godkjenn.builder()
				.brevdataId(BREVDATA_ID)
				.journalpostId(JOURNALPOST_ID)
				.dokumentInfoId(DOKUMENT_INFO_ID)
				.env(GODKJENT_MILJOE)
				.beskrivelse(BESKRIVELSE)
				.pngPages(Arrays.asList(new byte[0]))
				.build();
	}

	public static Dokumentmal createDokumentmal(){
		return Dokumentmal.builder()
				.dokumentmalId(DOKUMENTMAL_ID)
				.malId(MAL_ID)
				.redigerbar(true)
				.tittel(TITLE)
				.brevpakke(createBrevPakke())
				.build();
	}

	public static Brevpakke createBrevPakke(){
		return Brevpakke.builder()
				.brevpakkeId(BREVPAKKE_ID)
				.navn("Melosys")
				.build();
	}

	public static Brevdata createBrevData(){
		return Brevdata.builder()
				.brevdataId(BREVDATA_ID)
				.dokumentmal(createDokumentmal())
				.beskrivelse(BESKRIVELSE)
				.xmlInnhold(XML_INNHOLD)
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
				.godkjentAv(GODKJENT_AV)
				.build();

	}

	public static FilInfo createFilinfo() {

		return FilInfo.builder()
				.filInfoId(FILINFO_ID)
				.fil(FIL)
				.filnavn("page_pdf")
				.dokumentvariant(createDokumentVariant())
				.filtypeKode(FiltypeKode.PDF)
				.build();
	}




	public static final String XML_INNHOLD = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
			"<brevdata xmlns=\"http://nav.no/dok/pesysbrev/v1/000117\">\n" +
			"    <felles xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
			"            xmlns:f=\"http://nav.no/dok/pesysbrev/felles/v1/PesysFelles\"\n" +
			"            xmlns:aktoer=\"http://nav.no/dok/pesysbrev/felles/v1/Aktoer\"\n" +
			"            xmlns:sakspart=\"http://nav.no/dok/pesysbrev/felles/v1/Sakspart\"\n" +
			"            xmlns:mottaker=\"http://nav.no/dok/pesysbrev/felles/v1/Mottaker\"\n" +
			"            xmlns:norskPostadresse=\"http://nav.no/dok/pesysbrev/felles/v1/NorskPostadresse\"\n" +
			"            xmlns:sakbehandler=\"http://nav.no/dok/pesysbrev/felles/v1/Saksbehandler\"\n" +
			"            xmlns:kontaktinformasjon=\"http://nav.no/dok/pesysbrev/felles/v1/Kontaktinformasjon\"\n" +
			"            xmlns:navEnhet=\"http://nav.no/dok/pesysbrev/felles/v1/NavEnhet\">\n" +
			"        <f:spraakkode>EN</f:spraakkode>\n" +
			"        <f:fagsaksnummer>***gammelt_fnr***</f:fagsaksnummer>\n" +
			"        <f:navnAvsenderEnhet>Pensjon Inc</f:navnAvsenderEnhet>\n" +
			"        <f:automatiskBehandlet>true</f:automatiskBehandlet>\n" +
			"        <f:dokumentDato>2017-11-17</f:dokumentDato>\n" +
			"        <f:sakspart>\n" +
			"            <aktoer:id>***gammelt_fnr***</aktoer:id>\n" +
			"            <aktoer:typeKode>PERSON</aktoer:typeKode>\n" +
			"            <aktoer:navn>Her Majesty The Duchess of York: Queen Latifa</aktoer:navn>\n" +
			"            <sakspart:diskresjonskode>true</sakspart:diskresjonskode>\n" +
			"        </f:sakspart>\n" +
			"        <f:mottaker>\n" +
			"            <aktoer:id>***gammelt_fnr***</aktoer:id>\n" +
			"            <aktoer:typeKode>PERSON</aktoer:typeKode>\n" +
			"            <aktoer:navn>Her Majesty The Duchess of York: Queen Latifa</aktoer:navn>\n" +
			"            <mottaker:kortNavn>Queen Latifa</mottaker:kortNavn>\n" +
			"            <mottaker:adresse xsi:type=\"norskPostadresse:NorskPostadresse\">\n" +
			"                <norskPostadresse:adresselinje1>adresselinje1</norskPostadresse:adresselinje1>\n" +
			"                <norskPostadresse:adresselinje2>adresselinje2</norskPostadresse:adresselinje2>\n" +
			"                <norskPostadresse:adresselinje3>adresselinje3</norskPostadresse:adresselinje3>\n" +
			"                <norskPostadresse:postnummer>0130</norskPostadresse:postnummer>\n" +
			"                <norskPostadresse:poststed>Oslo</norskPostadresse:poststed>\n" +
			"                <norskPostadresse:land>NORGE</norskPostadresse:land>\n" +
			"            </mottaker:adresse>\n" +
			"        </f:mottaker>\n" +
			"        <f:signerendeSaksbehandler>\n" +
			"            <sakbehandler:ansattId>B342586</sakbehandler:ansattId>\n" +
			"            <sakbehandler:navn>Tormund Giantsbane</sakbehandler:navn>\n" +
			"            <sakbehandler:enhet>NAV Sentrum i bygda</sakbehandler:enhet>\n" +
			"        </f:signerendeSaksbehandler>\n" +
			"        <f:signerendeBeslutter>\n" +
			"            <sakbehandler:ansattId>O837534</sakbehandler:ansattId>\n" +
			"            <sakbehandler:navn>Sandor Clegane</sakbehandler:navn>\n" +
			"            <sakbehandler:enhet>Sentrale NAV i hovedstaden</sakbehandler:enhet>\n" +
			"        </f:signerendeBeslutter>\n" +
			"        <f:kontaktinformasjon>\n" +
			"            <kontaktinformasjon:telefonnummer>55553333</kontaktinformasjon:telefonnummer>\n" +
			"            <kontaktinformasjon:nettsted>nav.no.alderspensjon</kontaktinformasjon:nettsted>\n" +
			"            <kontaktinformasjon:postadresse>\n" +
			"                <navEnhet:enhetsId>TKN5427</navEnhet:enhetsId>\n" +
			"                <navEnhet:enhetsNavn>Pensjon Inc.</navEnhet:enhetsNavn>\n" +
			"                <navEnhet:adresse>\n" +
			"                    <norskPostadresse:adresselinje1>Postboks 6944 St.Olavs plass</norskPostadresse:adresselinje1>\n" +
			"                    <norskPostadresse:postnummer>0130</norskPostadresse:postnummer>\n" +
			"                    <norskPostadresse:poststed>OSLO</norskPostadresse:poststed>\n" +
			"                    <norskPostadresse:land>NORGE</norskPostadresse:land>\n" +
			"                </navEnhet:adresse>\n" +
			"            </kontaktinformasjon:postadresse>\n" +
			"        </f:kontaktinformasjon>\n" +
			"        <f:returadresse>\n" +
			"            <navEnhet:enhetsId>TKN6675</navEnhet:enhetsId>\n" +
			"            <navEnhet:enhetsNavn>Pensjon Inc.</navEnhet:enhetsNavn>\n" +
			"            <navEnhet:adresse>\n" +
			"                <norskPostadresse:adresselinje1>Postboks 6944 St.Olavs plass</norskPostadresse:adresselinje1>\n" +
			"                <norskPostadresse:postnummer>0130</norskPostadresse:postnummer>\n" +
			"                <norskPostadresse:poststed>OSLO</norskPostadresse:poststed>\n" +
			"                <norskPostadresse:land>NORGE</norskPostadresse:land>\n" +
			"            </navEnhet:adresse>\n" +
			"        </f:returadresse>\n" +
			"    </felles>\n" +
			"    <fag xmlns:alderspensjon=\"http://nav.no/dok/pesysbrev/fag/v4/Alderspensjon\"\n" +
			"         xmlns:krav=\"http://nav.no/dok/pesysbrev/fag/v3/Krav\"\n" +
			"\t\t xmlns:person=\"http://nav.no/dok/pesysbrev/fag/v3/Person\"\n" +
			"\t\t xmlns:alderspensjonPerManed=\"http://nav.no/dok/pesysbrev/fag/v1/AlderspensjonPerManed\"\n" +
			"         xmlns:inngangOgEksportVurdering=\"http://nav.no/dok/pesysbrev/fag/v1/InngangOgEksportVurdering\"\n" +
			"         xmlns:vedtak=\"http://nav.no/dok/pesysbrev/fag/v1/Vedtak\"\n" +
			"         xmlns:ytelseskomponentInformasjon=\"http://nav.no/dok/pesysbrev/fag/v1/YtelseskomponentInformasjon\"\n" +
			"         xmlns:ytelseskomponentListe=\"http://nav.no/dok/pesysbrev/fag/v1/YtelseskomponentListe\"\n" +
			"         xmlns:ytelseskomponent=\"http://nav.no/dok/pesysbrev/fag/v1/Ytelseskomponent\">\n" +
			"        <alderspensjonVedVirk>\n" +
			"            <alderspensjon:andelKap19></alderspensjon:andelKap19>\n" +
			"            <alderspensjon:andelKap20></alderspensjon:andelKap20>\n" +
			"            <alderspensjon:erEksportberegnet>true</alderspensjon:erEksportberegnet>\n" +
			"            <alderspensjon:garantipensjonInnvilget></alderspensjon:garantipensjonInnvilget>\n" +
			"            <alderspensjon:garantitilleggInnvilget></alderspensjon:garantitilleggInnvilget>\n" +
			"            <alderspensjon:gjenlevenderettAnvendt>true</alderspensjon:gjenlevenderettAnvendt>\n" +
			"            <alderspensjon:godkjentYrkesskade></alderspensjon:godkjentYrkesskade>\n" +
			"            <alderspensjon:grunnpensjonErAvkortet></alderspensjon:grunnpensjonErAvkortet>\n" +
			"            <alderspensjon:grunnpensjonSats>11</alderspensjon:grunnpensjonSats>\n" +
			"            <alderspensjon:harEndretPensjon>true</alderspensjon:harEndretPensjon>\n" +
			"            <alderspensjon:innvilgetFor67>true</alderspensjon:innvilgetFor67>\n" +
			"            <alderspensjon:minstenivaIndividuellInnvilget></alderspensjon:minstenivaIndividuellInnvilget>\n" +
			"            <alderspensjon:minstenivaPensjonistParInnvilget></alderspensjon:minstenivaPensjonistParInnvilget>\n" +
			"            <alderspensjon:opphortBarnetillegg></alderspensjon:opphortBarnetillegg>\n" +
			"            <alderspensjon:opphortEktefelletillegg></alderspensjon:opphortEktefelletillegg>\n" +
			"            <alderspensjon:pensjonstilleggInnvilget></alderspensjon:pensjonstilleggInnvilget>\n" +
			"            <alderspensjon:privatAFPErBrukt>true</alderspensjon:privatAFPErBrukt>\n" +
			"            <alderspensjon:regelverkType>AP2011</alderspensjon:regelverkType>\n" +
			"            <alderspensjon:saertilleggInnvilget>false</alderspensjon:saertilleggInnvilget>\n" +
			"            <alderspensjon:skjermingstilleggInnvilget>true</alderspensjon:skjermingstilleggInnvilget>\n" +
			"            <alderspensjon:tilleggspensjonInnvilget>false</alderspensjon:tilleggspensjonInnvilget>\n" +
			"            <alderspensjon:totalPensjon>100</alderspensjon:totalPensjon>\n" +
			"            <alderspensjon:uforeKombinertMedAlder>true</alderspensjon:uforeKombinertMedAlder>\n" +
			"            <alderspensjon:uttaksgrad>10</alderspensjon:uttaksgrad>\n" +
			"        </alderspensjonVedVirk>\n" +
			"        <bruker>\n" +
			"            <person:fodselsdato>1991-09-12</person:fodselsdato>\n" +
			"            <person:borINorge>false</person:borINorge>\n" +
			"            <person:borIAvtaleland>true</person:borIAvtaleland>\n" +
			"            <person:brukerUnder18Ar>true</person:brukerUnder18Ar>\n" +
			"            <person:sivilstand>SAMBOER3-2</person:sivilstand>\n" +
			"            <person:faktiskBostedsland>Sverige</person:faktiskBostedsland>\n" +
			"            <person:borIEOS>false</person:borIEOS>\n" +
			"        </bruker>\n" +
			"        <krav>\n" +
			"            <krav:mottattDato>2016-11-24</krav:mottattDato>\n" +
			"            <krav:virkDatoFom>2017-01-01</krav:virkDatoFom>\n" +
			"            <krav:AFPPrivat>true</krav:AFPPrivat>\n" +
			"            <krav:arsak>UTTAKSGRAD</krav:arsak>\n" +
			"            <krav:erForstegangsbehandling>true</krav:erForstegangsbehandling>\n" +
			"            <krav:erForstegangsbehandletNorgeUtland>true</krav:erForstegangsbehandletNorgeUtland>\n" +
			"            <krav:norgeBehandlendeLand>true</krav:norgeBehandlendeLand>\n" +
			"            <krav:erMellombehandling>true</krav:erMellombehandling>\n" +
			"            <krav:erSluttbehandlingNorgeUtland>true</krav:erSluttbehandlingNorgeUtland>\n" +
			"            <krav:kravInitiertAv>NAV</krav:kravInitiertAv>\n" +
			"            <krav:erForeldrelos>true</krav:erForeldrelos>\n" +
			"        </krav>\n" +
			"        <beregnetPensjonPerManedVedVirk>\n" +
			"            <alderspensjonPerManed:virkDatoFom>2015-12-31</alderspensjonPerManed:virkDatoFom>\n" +
			"            <alderspensjonPerManed:virkDatoTom>2016-06-01</alderspensjonPerManed:virkDatoTom>\n" +
			"            <alderspensjonPerManed:grunnpensjon/>\n" +
			"            <alderspensjonPerManed:tilleggspensjon/>\n" +
			"            <alderspensjonPerManed:sartillegg/>\n" +
			"            <alderspensjonPerManed:pensjonstillegg/>\n" +
			"            <alderspensjonPerManed:fasteUtgifter/>\n" +
			"            <alderspensjonPerManed:familieTillegg/>\n" +
			"            <alderspensjonPerManed:skjermingstillegg/>\n" +
			"            <alderspensjonPerManed:minstenivaIndividuell/>\n" +
			"            <alderspensjonPerManed:minstenivaPensjonistPar/>\n" +
			"            <alderspensjonPerManed:inntektspensjon/>\n" +
			"            <alderspensjonPerManed:garantipensjon/>\n" +
			"            <alderspensjonPerManed:garantitillegg/>\n" +
			"            <alderspensjonPerManed:gjenlevendetillegg/>\n" +
			"            <alderspensjonPerManed:beregnetEtter>EGEN</alderspensjonPerManed:beregnetEtter>\n" +
			"            <alderspensjonPerManed:fullTrygdetid>true</alderspensjonPerManed:fullTrygdetid>\n" +
			"            <alderspensjonPerManed:flyktningstatusErBrukt/>\n" +
			"            <alderspensjonPerManed:brukersSivilstand>EKTEFELLE</alderspensjonPerManed:brukersSivilstand>\n" +
			"            <alderspensjonPerManed:grunnbelop>35000</alderspensjonPerManed:grunnbelop>\n" +
			"            <alderspensjonPerManed:totalPensjon>65500</alderspensjonPerManed:totalPensjon>\n" +
			"            <alderspensjonPerManed:avdodFlyktningstatusErBrukt>false</alderspensjonPerManed:avdodFlyktningstatusErBrukt>\n" +
			"        </beregnetPensjonPerManedVedVirk>\n" +
			"        <inngangOgEksportVurdering>\n" +
			"            <inngangOgEksportVurdering:eksportUngUforeUngDod>false</inngangOgEksportVurdering:eksportUngUforeUngDod>\n" +
			"            <inngangOgEksportVurdering:eksportForbud>TPUNGUFOR_ALDER</inngangOgEksportVurdering:eksportForbud>\n" +
			"            <inngangOgEksportVurdering:eksportBeregnetUtenGarantipensjon>false</inngangOgEksportVurdering:eksportBeregnetUtenGarantipensjon>\n" +
			"            <inngangOgEksportVurdering:eksportTrygdeavtaleAvtaleland>false</inngangOgEksportVurdering:eksportTrygdeavtaleAvtaleland>\n" +
			"            <inngangOgEksportVurdering:eksportTrygdeavtaleEOS>false</inngangOgEksportVurdering:eksportTrygdeavtaleEOS>\n" +
			"            <inngangOgEksportVurdering:minst20ArTrygdetid>false</inngangOgEksportVurdering:minst20ArTrygdetid>\n" +
			"            <inngangOgEksportVurdering:oppfyltVedSammenleggingKap19>true</inngangOgEksportVurdering:oppfyltVedSammenleggingKap19>\n" +
			"            <inngangOgEksportVurdering:oppfyltVedSammenleggingKap20>false</inngangOgEksportVurdering:oppfyltVedSammenleggingKap20>\n" +
			"        </inngangOgEksportVurdering>\n" +
			"        <vedtak>\n" +
			"            <vedtak:begrunnelse/>\n" +
			"            <vedtak:resultat>INNVL</vedtak:resultat>\n" +
			"            <vedtak:etterbetaling>true</vedtak:etterbetaling>\n" +
			"        </vedtak>\n" +
			"        <ytelseskomponentInformasjon>\n" +
			"            <ytelseskomponentInformasjon:YtelseskomponentListe>\n" +
			"                <ytelseskomponentListe:ytelseskomponent>\n" +
			"                    <ytelseskomponent:ytelseskomponentOkt>true</ytelseskomponent:ytelseskomponentOkt>\n" +
			"                    <ytelseskomponent:ytelsesKomponentType>PE</ytelseskomponent:ytelsesKomponentType>\n" +
			"                    <ytelseskomponent:innvilgetForrigePeriode>true</ytelseskomponent:innvilgetForrigePeriode>\n" +
			"                </ytelseskomponentListe:ytelseskomponent>\n" +
			"                <ytelseskomponentListe:ytelseskomponent>\n" +
			"                    <ytelseskomponent:ytelseskomponentOkt>false</ytelseskomponent:ytelseskomponentOkt>\n" +
			"                    <ytelseskomponent:ytelsesKomponentType>PE</ytelseskomponent:ytelsesKomponentType>\n" +
			"                    <ytelseskomponent:innvilgetForrigePeriode>true</ytelseskomponent:innvilgetForrigePeriode>\n" +
			"                </ytelseskomponentListe:ytelseskomponent>\n" +
			"            </ytelseskomponentInformasjon:YtelseskomponentListe>\n" +
			"            <ytelseskomponentInformasjon:belopEndring>ENDR_OKT</ytelseskomponentInformasjon:belopEndring>\n" +
			"        </ytelseskomponentInformasjon>\n" +
			"    </fag>\n" +
			"    <vedleggsListe xmlns:vedleggsliste=\"http://nav.no/dok/pesysbrev/felles/v1/VedleggsListe\"\n" +
			"                   xmlns:vedlegg=\"http://nav.no/dok/pesysbrev/felles/v1/Vedlegg\">\n" +
			"        <vedleggsliste:vedlegg>\n" +
			"            <vedlegg:dokumentTypeId>V00001</vedlegg:dokumentTypeId>\n" +
			"            <vedlegg:versjon>2</vedlegg:versjon>\n" +
			"        </vedleggsliste:vedlegg>\n" +
			"        <vedleggsliste:vedlegg>\n" +
			"            <vedlegg:dokumentTypeId>V00002</vedlegg:dokumentTypeId>\n" +
			"        </vedleggsliste:vedlegg>\n" +
			"    </vedleggsListe>\n" +
			"</brevdata>";
}
