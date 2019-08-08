package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "DOKUMENTVARIANT")
public class Dokumentvariant extends AbstractDomainObject {

	private static final long serialVersionUID = ***gammelt_fnr***84131134L;

	private static final String DOKUMENTVARIANT_SEQ = "DOKUMENTVARIANT_SEQ";

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = DOKUMENTVARIANT_SEQ)
	@SequenceGenerator(name = DOKUMENTVARIANT_SEQ, sequenceName = DOKUMENTVARIANT_SEQ, allocationSize = 1)
	@Column(name = "dokumentvariant_id")
	private Long dokumentvariantId;

	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "dokumentmal_id", nullable = false)
	private Dokumentmal dokumentmal;

	@JsonIgnore
	@OneToOne
	@JoinColumn(name = "brevdata_id", nullable = false)
	private Brevdata brevdata;

	@Column(name = "beskrivelse")
	private String beskrivelse;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(name = "godkjent_dato", nullable = false, columnDefinition = "TIMESTAMP")
	@Type(type = "org.jadira.usertype.dateandtime.threeten.PersistentLocalDateTime")
	private LocalDateTime godkjentDato;

	@Column(name = "godkjent_av", nullable = false)
	private String godkjentAv;

	@Column(name = "godkjent_miljoe", nullable = false)
	private String godkjentMiljoe;

	@Column(name = "er_redigert", nullable = false)
	private Boolean erRedigert = false;
}
