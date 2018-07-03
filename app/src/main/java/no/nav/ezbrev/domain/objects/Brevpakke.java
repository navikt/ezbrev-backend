package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "BREVPAKKE", uniqueConstraints = @UniqueConstraint(columnNames = {"navn", "brevpakke_versjon"}))
public class Brevpakke extends AbstractDomainObject {

	private static final long serialVersionUID = ***gammelt_fnr***1165477L;

	private static final String BREVPAKKE_SEQ = "BREVPAKKE_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = BREVPAKKE_SEQ)
	@SequenceGenerator(name = BREVPAKKE_SEQ, sequenceName = BREVPAKKE_SEQ, allocationSize = 1)
	@Column(name = "brevpakke_id")
	private Long brevpakkeId;
	@Column(name = "navn", nullable = false)
	private String navn;
	@Column(name = "brevpakke_versjon", nullable = false)
	private String brevpakkeVersjon;
	@Column(name = "brevpakke_sort_versjon", nullable = false)
	private String brevpakkeSorterbarVersjon;
	@Column(name = "leveranse", nullable = false)
	private String leveranse;
	@JsonIgnore
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "forrige_brevpakke_id")
	private Brevpakke forrigeBrevpakke;
	@JsonIgnore
	@OneToOne(fetch = FetchType.LAZY, mappedBy = "forrigeBrevpakke")
	private Brevpakke nesteBrevpakke;

}
