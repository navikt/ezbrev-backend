package no.nav.ezbrev.domain.to;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Godkjenn {
	private Long brevdataId;
	private String env;
	private String beskrivelse;
	private String journalpostId;
	private String dokumentInfoId;

	private List<byte[]> pngPages;
	private byte[] pdf;
}
