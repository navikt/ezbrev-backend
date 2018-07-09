package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegtestTo {
    private String brevmal;
    private Long brevdataId;
    private double percentage;
}
