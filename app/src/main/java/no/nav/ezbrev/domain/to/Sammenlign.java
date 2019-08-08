package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sammenlign {
    private String env;
    private String journalpostId;
    private String dokumentInfoId;
    private String brevmal;
    private Long brevdataId;
    private String xmlData;
}