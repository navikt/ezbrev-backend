package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "BREVDATA_HISTORIKK")
public class BrevdataHistorikk extends AbstractDomainObject {

	private static final long serialVersionUID = 791314874443L;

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
