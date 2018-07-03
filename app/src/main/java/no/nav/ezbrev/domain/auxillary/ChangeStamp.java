package no.nav.ezbrev.domain.auxillary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ChangeStamp used to track changes in domain objects.
 *
 * @author Thomas Eugen Bjørge, Visma Consulting
 */
@Embeddable
public class ChangeStamp implements Serializable {

	private static final long serialVersionUID = ***gammelt_fnr***562288L;

	@Column(name = "opprettet_av", nullable = false, updatable = false)
	private String opprettetAv;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(name = "opprettet_dato", nullable = false, updatable = false, columnDefinition = "TIMESTAMP")
	@Type(type = "org.jadira.usertype.dateandtime.threeten.PersistentLocalDateTime")
	private LocalDateTime opprettetDato;

	@Column(name = "endret_av")
	private String endretAv;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(name = "endret_dato", columnDefinition = "TIMESTAMP")
	@Type(type = "org.jadira.usertype.dateandtime.threeten.PersistentLocalDateTime")
	private LocalDateTime endretDato;

	/**
	 * Constructs a new ChangeStamp. The constructor should only be called once, when the object embedding this
	 * <code>ChangeStamp</code> object is actually created for the first time.
	 *
	 * @param userId the user id that creates object embedding this <code>ChangeStamp</code> object
	 */
	public ChangeStamp(String userId) {
		this.opprettetAv = userId;
		opprettetDato = LocalDateTime.now();
	}

	/**
	 * No-arg constructor should only be used by persistence provider.
	 * The application should use the parameterized constructor.
	 */
	ChangeStamp() {
	}

	ChangeStamp(String opprettetAv, LocalDateTime opprettetDato, String endretAv, LocalDateTime endretDato) {
		this.opprettetAv = opprettetAv;
		this.opprettetDato = opprettetDato;
		this.endretAv = endretAv;
		this.endretDato = endretDato;
	}

	/**
	 * Method called whenever the object embedding this <code>ChangeStamp</code> object has been updated.
	 *
	 * @param userId user id that made the update
	 */
	public void updatedBy(String userId) {
		endretAv = userId;
		endretDato = LocalDateTime.now();
	}

	/**
	 * Getter for the opprettetAv property.
	 *
	 * @return the opprettetAv
	 */
	public String getOpprettetAv() {
		return opprettetAv;
	}

	/**
	 * Getter for the opprettetDato property.
	 *
	 * @return the opprettetDato
	 */
	public LocalDateTime getOpprettetDato() {
		return opprettetDato;
	}

	/**
	 * Getter for the endretAv property.
	 *
	 * @return the endretAv
	 */
	public String getEndretAv() {
		return endretAv;
	}

	/**
	 * Getter for the endretDato property.
	 *
	 * @return the endretDato
	 */
	public LocalDateTime getEndretDato() {
		return endretDato;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String toString() {
		return "ChangeStamp [opprettetAv=" + opprettetAv + ", opprettetDato=" + opprettetDato + ", endretAv=" + endretAv
				+ ", endretDato=" + endretDato + "]";
	}

}
