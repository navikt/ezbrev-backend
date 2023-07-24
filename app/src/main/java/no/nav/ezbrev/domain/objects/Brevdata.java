package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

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

	private static final long serialVersionUID = 132489364878443L;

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
