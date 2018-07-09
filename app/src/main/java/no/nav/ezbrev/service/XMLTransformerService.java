package no.nav.ezbrev.service;

import com.ctc.wstx.stax.WstxEventFactory;
import com.ctc.wstx.stax.WstxInputFactory;
import com.ctc.wstx.stax.WstxOutputFactory;

import javax.xml.namespace.QName;
import javax.xml.stream.*;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class XMLTransformerService {

	private static final XMLInputFactory XML_INPUT_FACTORY = new WstxInputFactory();
	private static final XMLOutputFactory XML_OUTPUT_FACTORY = new WstxOutputFactory();
	private static final XMLEventFactory XML_EVENT_FACTORY = new WstxEventFactory();

	private static String brevTest = "<dok:produserIkkeRedigerbartDokument xmlns:dok='http://nav.no/melding/virksomhet/dokumentproduksjon'>\n" +
			"    <dokumentbestillingsinformasjon>\n" +
			"        <batchId>string</batchId>\n" +
			"        <bestillingsId>bestillingidValue</bestillingsId>\n" +
			"        <!--Optional:-->\n" +
			"        <utledRegisterInfo>true</utledRegisterInfo>\n" +
			"        <dokumenttypeId>000001</dokumenttypeId>\n" +
			"        <bestillendeFagsystemkode>FS22</bestillendeFagsystemkode>\n" +
			"        <bruker xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:type='dok:Person'>\n" +
			"            <personidentifikator>***gammelt_fnr***</personidentifikator>\n" +
			"            <navn>Bjarne Betjent</navn>\n" +
			"        </bruker>\n" +
			"        <mottaker xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:type='dok:Person'>\n" +
			"            <personidentifikator>***gammelt_fnr***</personidentifikator>\n" +
			"            <navn>Max Mekker</navn>\n" +
			"        </mottaker>\n" +
			"        <!--Optional:-->\n" +
			"        <arkivsak>\n" +
			"            <journalsakId>string</journalsakId>\n" +
			"            <sakstilhoerendeFagsystemkode>AO01</sakstilhoerendeFagsystemkode>\n" +
			"        </arkivsak>\n" +
			"        <dokumenttilhoerendeFagomraadekode>SAP</dokumenttilhoerendeFagomraadekode>\n" +
			"        <journalfoerendeEnhet>string</journalfoerendeEnhet>\n" +
			"        <!--Optional:-->\n" +
			"        <saksbehandlernavn>string</saksbehandlernavn>\n" +
			"        <!--Optional:-->\n" +
			"        <adresse xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:type='dok:NorskPostadresse'>\n" +
			"            <adresselinje1>Adresselinje 1</adresselinje1>\n" +
			"            <adresselinje2>Adresselinje 2</adresselinje2>\n" +
			"            <adresselinje3>Adresselinje 3</adresselinje3>\n" +
			"            <postnummer>3960</postnummer>\n" +
			"            <poststed>Stathelle</poststed>\n" +
			"            <land>NO</land>\n" +
			"        </adresse>\n" +
			"    </dokumentbestillingsinformasjon>\n" +
			"    <!--You may enter ANY elements at this point-->\n" +
			"    <brevdata>\n" +
			"        <felles>\n" +
			"            <spraakkode>NB</spraakkode>\n" +
			"            <fagsaksnummer>1</fagsaksnummer>\n" +
			"            <signerendeSaksbehandler>\n" +
			"                <signerendeSaksbehandlerNavn>Ola Normann (Saksbehandler)</signerendeSaksbehandlerNavn>\n" +
			"            </signerendeSaksbehandler>\n" +
			"            <sakspart>\n" +
			"                <sakspartId>***gammelt_fnr***</sakspartId>\n" +
			"                <sakspartTypeKode>PERSON</sakspartTypeKode>\n" +
			"                <sakspartNavn>adsdas</sakspartNavn>\n" +
			"            </sakspart>\n" +
			"            <mottaker>\n" +
			"                <mottakerId>***gammelt_fnr***</mottakerId>\n" +
			"                <mottakerTypeKode>PERSON</mottakerTypeKode>\n" +
			"                <mottakerNavn>Donald Duck</mottakerNavn>\n" +
			"                <mottakerAdresse>\n" +
			"                    <adresselinje1>Testveien 13</adresselinje1>\n" +
			"                    <adresselinje2/>\n" +
			"                    <adresselinje3/>\n" +
			"                    <postNr>1366</postNr>\n" +
			"                    <poststed>LYSAKER</poststed>\n" +
			"                    <land>Norge</land>\n" +
			"                </mottakerAdresse>\n" +
			"            </mottaker>\n" +
			"            <navnAvsenderEnhet>Nav Bjerke</navnAvsenderEnhet>\n" +
			"            <kontaktInformasjon>\n" +
			"                <kontaktTelefonnummer>55 55 33 33</kontaktTelefonnummer>\n" +
			"                <returadresse>\n" +
			"                    <navEnhetsNavn>NAV Bjerke</navEnhetsNavn>\n" +
			"                    <adresselinje>Postboks 2983, Sluppen</adresselinje>\n" +
			"                    <postNr>7438</postNr>\n" +
			"                    <poststed>TRONDHEIM</poststed>\n" +
			"                </returadresse>\n" +
			"                <postadresse>\n" +
			"                    <navEnhetsNavn>NAV Bjerke</navEnhetsNavn>\n" +
			"                    <adresselinje>Postboks 2983, Sluppen</adresselinje>\n" +
			"                    <postNr>7438</postNr>\n" +
			"                    <poststed>TRONDHEIM</poststed>\n" +
			"                </postadresse>\n" +
			"                <besoksadresse>\n" +
			"                    <adresselinje>Bassengbakken 1</adresselinje>\n" +
			"                    <postNr>7042</postNr>\n" +
			"                    <poststed>TRONDHEIM</poststed>\n" +
			"                </besoksadresse>\n" +
			"            </kontaktInformasjon>\n" +
			"        </felles>\n" +
			"        <fag>\n" +
			"            <aktivitetsNavn>asd</aktivitetsNavn>\n" +
			"            <aktivitetsType>IGVAL</aktivitetsType>\n" +
			"            <svarslipp>false</svarslipp>\n" +
			"            <moteInfo>\n" +
			"                <moteKontakt>adsd</moteKontakt>\n" +
			"                <dato>2017-01-01</dato>\n" +
			"                <klokkeslett>22:01</klokkeslett>\n" +
			"                <sted>D</sted>\n" +
			"                <fristDato>2017-01-01</fristDato>\n" +
			"            </moteInfo>\n" +
			"            <visReaksjon>false</visReaksjon>\n" +
			"        </fag>\n" +
			"    </brevdata>\n" +
			"</dok:produserIkkeRedigerbartDokument>";


	public String transformXML(String brevdata) {

		//brevdata= brevTest;

		try (ByteArrayInputStream inputStream = new ByteArrayInputStream(brevdata.getBytes(StandardCharsets.UTF_8));
			 StringWriter stringWriter = new StringWriter()){

			XMLEventReader reader = XML_INPUT_FACTORY.createXMLEventReader(inputStream, StandardCharsets.UTF_8.displayName());
			XMLEventWriter writer = XML_OUTPUT_FACTORY.createXMLEventWriter(stringWriter);

			while (reader.hasNext()) {
				XMLEvent event = (XMLEvent) reader.next();

				if (event.isStartDocument()) { //Skip XML-Declaration
					continue;
				}
				if (event.isStartElement()) {
					StartElement s = event.asStartElement();
					event = XML_EVENT_FACTORY.createStartElement(new QName(s.getName().getLocalPart()),
							Collections.emptyIterator(),
							Collections.emptyIterator());
				}
				writer.add(event);
			}
			writer.flush();
			return stringWriter.toString();
		} catch (Exception e) {
			throw new IllegalArgumentException("Could not convert xml", e);
		}
	}

}
