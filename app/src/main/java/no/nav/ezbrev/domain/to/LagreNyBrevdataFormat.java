package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LagreNyBrevdataFormat {
    public String brevpakkenavn;
    public String dokumentmal;
    public String tittel;
    public boolean redigerbar;
    public String beskrivelse;
    public String Xml;
}
