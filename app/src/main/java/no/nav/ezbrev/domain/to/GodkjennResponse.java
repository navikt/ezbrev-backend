package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GodkjennResponse {
    private String message;
}
