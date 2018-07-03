package no.nav.ezbrev.domain.objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;
import no.nav.ezbrev.domain.auxillary.RestRef;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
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

	//Unødvendig?
	@Column(name = "godkjent_malversjon", nullable = false)
	private String godkjentMalversjon;

	//Undøvendig
	@Column(name = "er_redigert", nullable = false)
	private Boolean erRedigert = false;
}
