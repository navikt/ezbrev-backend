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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "BREVPAKKE", uniqueConstraints = @UniqueConstraint(columnNames = {"navn"}))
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
	@Column(name = "leveranse", nullable = false)
	private String leveranse;


}
