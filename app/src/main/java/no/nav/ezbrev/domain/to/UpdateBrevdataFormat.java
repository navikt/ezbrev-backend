package no.nav.ezbrev.domain.to;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBrevdataFormat {
    private Long brevdataId;
    private String xml;
    private String beskrivelse;
}
