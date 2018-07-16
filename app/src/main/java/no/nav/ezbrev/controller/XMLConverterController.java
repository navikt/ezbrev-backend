package no.nav.ezbrev.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.nav.ezbrev.service.XMLTransformerService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;

@RestController
@RequestMapping(value = "/rest/xmlconverter", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLConverterController {

	@Inject
	private XMLTransformerService xmlTransformerService;

	@RequestMapping(value = "/convert", method = RequestMethod.POST)
	public Xml convertXML(@RequestBody Xml brevdata) {
		return new Xml(xmlTransformerService.transformXML(brevdata.getXml()));
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static final class Xml {
		private String xml;
	}


}
