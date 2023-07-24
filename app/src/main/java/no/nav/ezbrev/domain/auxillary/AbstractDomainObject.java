package no.nav.ezbrev.domain.auxillary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Maps;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.capitalize;
import static org.apache.commons.lang3.StringUtils.uncapitalize;

/**
 * Base class for domain objects.
 *
 * @author Andreas Skomedal, Visma Consulting
 */
@MappedSuperclass
@SuppressWarnings("serial")
public abstract class AbstractDomainObject implements Serializable {

	@Embedded
	private ChangeStamp changeStamp;

	@JsonIgnore
	@Version
	@Column(name = "versjon", nullable = false)
	private long version;

	private static Map<Class<? extends AbstractDomainObject>, Method> idMethods = Maps.newConcurrentMap();

	/**
	 * Getter for the changeStamp property.
	 *
	 * @return the changeStamp
	 */
	public ChangeStamp getChangeStamp() {
		return changeStamp;
	}

	/**
	 * Setter for the changeStamp property.
	 *
	 * @param changeStamp the changeStamp to set
	 */
	public void setChangeStamp(ChangeStamp changeStamp) {
		this.changeStamp = changeStamp;
	}

	/**
	 * Getter for the version property.
	 *
	 * @return the version
	 */
	public long getVersion() {
		return version;
	}

	/**
	 * Setter for the version property.
	 *
	 * @param version the version to set
	 */
	protected void setVersion(long version) {
		this.version = version;
	}

	protected RestRef restRef(String childname) throws ReflectiveOperationException{
		return new RestRef(String.format("/%s/%d/%s", uncapitalize(this.getClass().getSimpleName()), findEntityId(), childname));
	}

	public Long findEntityId() throws ReflectiveOperationException{
		try {
			Class<? extends AbstractDomainObject> clazz = getClass();
			if (idMethods.containsKey(clazz)) {
				return (Long) idMethods.get(clazz).invoke(this);
			}
			for (Field field : clazz.getDeclaredFields()) {
				if (field.isAnnotationPresent(Id.class)) {
					Method method = clazz.getMethod("get" + capitalize(field.getName()));
					idMethods.put(clazz, method);
					return (Long) method.invoke(this);
				}
			}
		} catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
			throw new ReflectiveOperationException(String.format("Error fetching Id for Entity med feilmelding=%s", e.getMessage()));
		}
		throw new ReflectiveOperationException("Entity object missing Id annotated field");
	}

	public static String sortableVersjon(String versjon) {
		return versjon == null ? null : versjon.replaceAll("(\\d+)", "000000$1").replaceAll("0+(\\d{6})", "$1");
	}

	public static String unsortableVersjon(String versjon) {
		return versjon == null ? null : versjon.replaceAll("(^|\\.)0+(?!\\.|$)", "$1");
	}

	public static String generateFixedLengthRandomHex() {
		return Long.toHexString(0x1000000000000000L | UUID.randomUUID().getMostSignificantBits()).substring(1);
	}
}
