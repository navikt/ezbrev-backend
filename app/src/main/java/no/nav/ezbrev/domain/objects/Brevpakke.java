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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "BREVPAKKE", uniqueConstraints = @UniqueConstraint(columnNames = {"navn"}))
public class Brevpakke extends AbstractDomainObject {

	private static final long serialVersionUID = 569871354971165477L;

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
