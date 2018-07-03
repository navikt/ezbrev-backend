package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sammenlign {
    @NotNull
    private String env;
    @NotNull
    private String journalpostId;
    @NotNull
    private String dokumentInfoId;
    @NotNull
    private String brevdataId;
}

