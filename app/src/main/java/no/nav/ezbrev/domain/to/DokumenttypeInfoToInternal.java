package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Joakim Bjørnstad, Jbit AS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DokumenttypeInfoToInternal {
	private static final String ARKIVSYSTEM_JOARK = "JOARK";

	private String dokumenttypeId;
	private String dokumentTittel;
	private String arkivSystem;
	private boolean vedlegg;
	private String ikkeRedigerbarMalId;
	private String redigerbarMalId;
	private String malLogikkFil;
	private String malXsdReferanse;
	private String dokumentKategori;
	private boolean sensitivt;

	private String predefinertDistKanal;
	private String portoklasse;
	private Integer sikkerhetsnivaa;

	public boolean skalDokumentJournalfoeres() {
		return ARKIVSYSTEM_JOARK.equals(arkivSystem);
	}
}
