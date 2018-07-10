package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class InfoFrontend {
    private String malID;
    private String dokumentTittel;
    private boolean isRedigerbar;
    private String redigerbarMalId;
    private boolean hasVedlegg;
    private String brevPakke;
    private String brevpakkenavn;
}
