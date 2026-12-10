package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LagreNyBrevdataFormat {
	public String brevpakkenavn;
	public String dokumentmal;
	public String tittel;
	public boolean redigerbar;
	public String beskrivelse;
	public String Xml;
}
