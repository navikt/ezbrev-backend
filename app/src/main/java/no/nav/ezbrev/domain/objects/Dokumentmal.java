package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;

import java.io.Serial;

import static jakarta.persistence.GenerationType.SEQUENCE;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "DOKUMENTMAL", uniqueConstraints = @UniqueConstraint(columnNames = {"brevpakke_id", "malid"}))
@JsonInclude()
public class Dokumentmal extends AbstractDomainObject {

	@Serial
	private static final long serialVersionUID = 9854631464982314L;

	private static final String DOKUMENTMAL_SEQ = "DOKUMENTMAL_SEQ";

	@Id
	@GeneratedValue(strategy = SEQUENCE, generator = DOKUMENTMAL_SEQ)
	@SequenceGenerator(name = DOKUMENTMAL_SEQ, sequenceName = DOKUMENTMAL_SEQ, allocationSize = 1)
	@Column(name = "dokumentmal_id")
	private Long dokumentmalId;

	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "brevpakke_id", nullable = false)
	private Brevpakke brevpakke;

	@Column(name = "malid", nullable = false)
	private String malId;

	@Column(name = "tittel", nullable = false)
	private String tittel;

	@Column(name = "redigerbar", nullable = false)
	private Boolean redigerbar;

	@Column(name = "dokumenttype_id")
	private String dokumenttypeId;

	public String getDokumenttypeId(){
		return dokumenttypeId.replaceAll("\\D+", "");
	}

}
