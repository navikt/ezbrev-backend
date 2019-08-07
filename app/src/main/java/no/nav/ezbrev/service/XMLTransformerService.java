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

	public String transformXML(String brevdata) {

		try (ByteArrayInputStream inputStream = new ByteArrayInputStream(brevdata.getBytes(StandardCharsets.UTF_8));
			 StringWriter stringWriter = new StringWriter()){

			XMLEventReader reader = XML_INPUT_FACTORY.createXMLEventReader(inputStream, StandardCharsets.UTF_8.displayName());
			XMLEventWriter writer = XML_OUTPUT_FACTORY.createXMLEventWriter(stringWriter);

			while (reader.hasNext()) {
				XMLEvent event = (XMLEvent) reader.next();

				if (event.isStartDocument()) {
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
			throw new IllegalArgumentException("Could not convert xmlData", e);
		}
	}

}
