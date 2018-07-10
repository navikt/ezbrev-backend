package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SammenlignReply {
	private List<byte[]> sider;
    private List<byte[]> godkjent;
    private List<byte[]> ny;
    private List<String> unifiedDiff;
	private String godkjentMalversjon;
	private String godkjentMiljoe;
	private String godkjentAv;
	private String godkjentDato;
	private Integer errors;
	private Integer textErrorCount;
	private double percentage;
}
