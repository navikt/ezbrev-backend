package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import org.hibernate.annotations.BatchSize;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "FIL_INFO")
public class FilInfo extends AbstractDomainObject {

	private static final long serialVersionUID = 5467981311785554L;

	private static final String FIL_INFO_SEQ = "FIL_INFO_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = FIL_INFO_SEQ)
	@SequenceGenerator(name = FIL_INFO_SEQ, sequenceName = FIL_INFO_SEQ, allocationSize = 1)
	@Column(name = "fil_info_id")
	private Long filInfoId;
	@JsonIgnore
	@ManyToOne
	@BatchSize(size = 10)
	@JoinColumn(name = "dokumentvariant_id", nullable = false)
	private Dokumentvariant dokumentvariant;
	@Enumerated(EnumType.STRING)
	@Column(name = "filtype_kode", nullable = false)
	private FiltypeKode filtypeKode;
	@Column(name = "filnavn")
	private String filnavn;
	@Lob
	@Column(name = "fil", nullable = false)
	private byte[] fil;

	@JsonProperty("dokumentvariant")
	public Long getDokumentvariantId() {
		return dokumentvariant.getDokumentvariantId();
	}

}
