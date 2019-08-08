package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
@Getter
@Setter
public class GodkjentPdf {
    private byte[] pdf;
    private String godkjentAv;
    private String godkjentDato;
}
