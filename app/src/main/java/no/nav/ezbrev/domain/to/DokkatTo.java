package no.nav.ezbrev.domain.to;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DokkatTo {

	@Inject
	private RestTemplate restTemplate;

	private DokumentProduksjonsInfo dokumentProduksjonsInfo;
	private String dokumenttypeId;
	private String dokumentTittel;
	private InfoFrontend infoFrontend;


}
