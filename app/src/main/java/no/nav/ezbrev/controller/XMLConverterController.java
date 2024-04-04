package no.nav.ezbrev.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.service.XMLTransformerService;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static java.lang.String.format;
import static no.nav.ezbrev.config.mdc.MDCConstants.MDC_REQUEST_ID;
import static no.nav.ezbrev.exception.EzbrevAssert.hasText;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(value = "/rest/xmlconverter", produces = APPLICATION_JSON_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLConverterController {

	private final XMLTransformerService xmlTransformerService;

	public XMLConverterController(XMLTransformerService xmlTransformerService) {
		this.xmlTransformerService = xmlTransformerService;
	}

	@PostMapping(value = "/convert")
	public Xml convertXML(@RequestBody Xml brevdata) throws EzbrevFunctionalException {
		MDC.put(MDC_REQUEST_ID, "convertXML");
		hasText(brevdata.getXml(), "XML cannot be empty.");

		log.info("{} skal konvertere brevdata til XML med brevdata={}", MDC.get(MDC_REQUEST_ID), brevdata);
		try {
			return new Xml(xmlTransformerService.transformXML(brevdata.getXml()));
		} catch (Exception e) {
			log.warn("{} en feil har oppstått under konvertering av XML med feilmelding={}", MDC.get(MDC_REQUEST_ID), e.getMessage());
			throw new EzbrevFunctionalException(format("%s, Det oppstod en feil under forsøk på å konvertere XML. Feilmelding=%s", MDC.get(MDC_REQUEST_ID), e.getMessage()), e);
		}
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static final class Xml {
		private String xml;
	}
}
