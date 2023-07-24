package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CENSOR_SECTION")
public class Mask extends AbstractDomainObject {

	private static final long serialVersionUID = 716687318941164L;

	private static final String CENSOR_SECTION_SEQ = "CENSOR_SECTION_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = CENSOR_SECTION_SEQ)
	@SequenceGenerator(name = CENSOR_SECTION_SEQ, sequenceName = CENSOR_SECTION_SEQ, allocationSize = 1)
	@Column(name = "censor_section_id")
	private Long maskId;
	@NotNull
	@Column(name = "x_start", nullable = false)
	private Integer xStart;
	@NotNull
	@Column(name = "x_slutt", nullable = false)
	private Integer xSlutt;
	@NotNull
	@Column(name = "y_start", nullable = false)
	private Integer yStart;
	@NotNull
	@Column(name = "y_slutt", nullable = false)
	private Integer ySlutt;
	@NotNull
	@Column(name = "sidenr", nullable = false)
	private Integer sidenr;
	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "dokumentmal_id", nullable = false)
	private Dokumentmal dokumentmal;


	public Integer getWidth() {
		return getXSlutt() - getXStart();
	}

	public Integer getHeight() {
		return getYSlutt() - getYStart();
	}

	@JsonProperty("dokumentmal")
	public Long getDokumentmalId() {
		return dokumentmal.getDokumentmalId();
	}

	/**
	 * Ensures Slutt coordinates contains the highest values
	 */
	public void arrange() {
		if (xSlutt < xStart) {
			int t = xSlutt;
			xSlutt = xStart;
			xStart = t;
		}
		if (ySlutt < yStart) {
			int t = ySlutt;
			ySlutt = yStart;
			yStart = t;
		}
	}
}
