package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import javax.persistence.*;
import java.util.Date;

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
@Table(name = "DOKUMENTMAL",
		uniqueConstraints = @UniqueConstraint(columnNames = {"brevpakke_id", "malid"}))
@JsonInclude()
public class Dokumentmal extends AbstractDomainObject {

	private static final long serialVersionUID = ***gammelt_fnr***82314L;

	private static final String DOKUMENTMAL_SEQ = "DOKUMENTMAL_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = DOKUMENTMAL_SEQ)
	@SequenceGenerator(name = DOKUMENTMAL_SEQ, sequenceName = DOKUMENTMAL_SEQ, allocationSize = 1)
	@Column(name = "dokumentmal_id")
	private Long dokumentmalId;


	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "brevpakke_id", nullable = false)
	private Brevpakke brevpakke;

	@Column(name = "malid", nullable = false)
	private String malId;

	//unødvendig
	@Column(name = "dokumenttype_id")
	private String dokumenttypeId;

	@Column(name = "tittel", nullable = false)
	private String tittel;

	@Column(name = "redigerbar", nullable = false)
	private Boolean redigerbar;

	//unødvendig
	@Column(name = "mal_xsd_referanse")
	private String malXsdReferanse;

	public String getDokumenttypeId(){
		return dokumenttypeId.replaceAll("\\D+", "");
	}
}
