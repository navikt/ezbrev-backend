package no.nav.ezbrev.service;

import com.ctc.wstx.exc.WstxParsingException;
import com.ctc.wstx.stax.WstxEventFactory;
import com.ctc.wstx.stax.WstxInputFactory;
import com.ctc.wstx.stax.WstxOutputFactory;
import lombok.extern.slf4j.Slf4j;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventFactory;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Collections.emptyIterator;
import static javax.xml.stream.XMLInputFactory.SUPPORT_DTD;

@Slf4j
public class XMLTransformerService {

	private static final XMLInputFactory XML_INPUT_FACTORY = new WstxInputFactory();
	private static final XMLOutputFactory XML_OUTPUT_FACTORY = new WstxOutputFactory();
	private static final XMLEventFactory XML_EVENT_FACTORY = new WstxEventFactory();

	static {
		XML_INPUT_FACTORY.setProperty(SUPPORT_DTD, false);
	}

	public String transformXML(String brevdata) throws WstxParsingException {
		try (ByteArrayInputStream inputStream = new ByteArrayInputStream(brevdata.getBytes(UTF_8));
			 StringWriter stringWriter = new StringWriter()){

			XMLEventReader reader = XML_INPUT_FACTORY.createXMLEventReader(inputStream, UTF_8.displayName());

			XMLEventWriter writer = XML_OUTPUT_FACTORY.createXMLEventWriter(stringWriter);

			while (reader.hasNext()) {
				XMLEvent event = (XMLEvent) reader.next();

				if (event.isStartDocument()) {
					continue;
				}
				if (event.isStartElement()) {
					StartElement s = event.asStartElement();
					event = XML_EVENT_FACTORY.createStartElement(new QName(s.getName().getLocalPart()), emptyIterator(), emptyIterator());
				}
				writer.add(event);
			}
			writer.flush();

			return stringWriter.toString();
		} catch (WstxParsingException e) {
			log.warn("Possible XXE-attempt with error message=" + e.getMessage(), e);
			throw e;
		} catch (Exception e) {
			throw new IllegalArgumentException("Could not convert xml with error message=" + e.getMessage(), e);
		}
	}

}
