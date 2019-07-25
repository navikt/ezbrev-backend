package no.nav.ezbrev.domain.to;

import de.redsix.pdfcompare.PageArea;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SammenlignReply {
	private List<PageArea> pageAreas;
	private List<byte[]> sider;
    private List<String> unifiedDiff;
	private String godkjentAv;
	private String godkjentDato;
	private Integer errors;
	private Integer textErrorCount;
	private double percentage;
}
