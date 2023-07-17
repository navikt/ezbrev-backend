package no.nav.ezbrev.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.service.XMLTransformerService;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/rest/xmlconverter", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLConverterController {


	private final XMLTransformerService xmlTransformerService;

	public XMLConverterController(XMLTransformerService xmlTransformerService) {
		this.xmlTransformerService = xmlTransformerService;
	}

	@PostMapping(value = "/convert")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "convertXML"}, percentiles = {0.5, 0.95})
	public Xml convertXML(@RequestBody Xml brevdata) throws EzbrevFunctionalException, EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "convertXML");
		EzbrevAssert.notNull(brevdata, "XML cannot be empty.");
		try {
			log.info(String.format("%s, Konvertet brevdata til XML med brevedata=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), brevdata));
			return new Xml(xmlTransformerService.transformXML(brevdata.getXml()));
		} catch (Exception e) {
			log.warn(String.format("%s , Det oppstod en feil under forsøk på å konvertere XML. feilmedling=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
			throw new EzbrevFunctionalException(String.format("%s , Det oppstod en feil under forsøk på å konvertere XML. feilmedling=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()), e);


		}
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static final class Xml {
		private String xml;
	}
}
