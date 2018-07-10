package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class SammenlignPercentage {
    private String brevmal;
    private Long brevdataId;
}
