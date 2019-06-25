package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "BREVDATA")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Brevdata extends AbstractDomainObject {

	private static final long serialVersionUID = ***gammelt_fnr***8443L;

	private static final String BREVDATA_SEQ = "BREVDATA_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = BREVDATA_SEQ)
	@SequenceGenerator(name = BREVDATA_SEQ, sequenceName = BREVDATA_SEQ, allocationSize = 1)
	@Column(name = "brevdata_id", updatable = false)
	private Long brevdataId;

	//@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "dokumentmal_id", nullable = false)
	private Dokumentmal dokumentmal;

	@Column(name = "beskrivelse", nullable = false)
	private String beskrivelse;

	@Lob
	@Column(name = "xml_innhold", nullable = false)
	private String xmlInnhold;

}
