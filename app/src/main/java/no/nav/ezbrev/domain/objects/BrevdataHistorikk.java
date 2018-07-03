package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import javax.persistence.*;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "BREVDATA_HISTORIKK")
public class BrevdataHistorikk extends AbstractDomainObject {

	private static final long serialVersionUID = ***gammelt_fnr***3L;

	private static final String BREVDATA_HISTORIKK_SEQ = "BREVDATA_HISTORIKK_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = BREVDATA_HISTORIKK_SEQ)
	@SequenceGenerator(name = BREVDATA_HISTORIKK_SEQ, sequenceName = BREVDATA_HISTORIKK_SEQ, allocationSize = 1)
	@Column(name = "brevdata_historikk_id", updatable = false)
	private Long brevdataHistorikkId;

	@Column(name = "brevdata_id", nullable = false, updatable = false)
	private Long brevdataId;
	@Column(name = "logisk_id", nullable = false, updatable = false)
	private String logiskId;

	@Column(name = "mal_versjon", nullable = false, updatable = false)
	private String malVersjon;
	@Column(name = "brevdata_entity_versjon", nullable = false, updatable = false)
	private Long brevdataEntityVersjon;
	@Lob
	@Column(name = "xml_innhold", nullable = false, updatable = false)
	private String xmlInnhold;
	@Column(name = "beskrivelse", nullable = false)
	private String beskrivelse;
}
