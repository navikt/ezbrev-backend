package no.nav.ezbrev.domain.to;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
@Getter
@Setter
@Builder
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
