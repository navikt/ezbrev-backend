package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import javax.persistence.*;
import java.util.Date;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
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

	//Unødvendig
	@Column(name = "logisk_id")
	private String logiskId;

}
