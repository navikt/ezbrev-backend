package no.nav.ezbrev.domain.auxillary;

import no.nav.ezbrev.domain.Constants;
import org.slf4j.MDC;

import javax.persistence.EntityManager;


/**
 * Base class for builders.
 *
 * @param <T> The type to build.
 * @author Thomas Eugen Bjørge, Visma Consulting
 */
public abstract class Builder<T extends AbstractDomainObject> {
	private ChangeStamp changeStamp;

	public T build() {
		T build = doBuild();
		build.setChangeStamp(changeStamp);
		return build;
	}

	protected abstract T doBuild();

	/**
	 * Clone changestamp, should only be used in persistence context or test
	 *
	 * @param changeStamp orignal changestamp
	 * @param clazz       the type of this builder
	 * @return this builder
	 */
	@SuppressWarnings("unchecked")
	public <V extends Builder<T>> V changeStamp(ChangeStamp changeStamp, Class<V> clazz) {
		if (changeStamp != null) {
			this.changeStamp = new ChangeStamp(changeStamp.getOpprettetAv(), changeStamp.getOpprettetDato(),
					changeStamp.getEndretAv(), changeStamp.getEndretDato());
		}
		if (!(clazz.isAssignableFrom(this.getClass()))) {
			throw new RuntimeException("incorrect class param");
		}
		return (V) this;
	}

	/**
	 * Clone changestamp, should only be used in persistence context
	 *
	 * @param changeStamp orignal changestamp
	 * @return this builder
	 */
	@SuppressWarnings("unchecked")
	public Builder<T> changeStamp(ChangeStamp changeStamp) {
		if (changeStamp != null) {
			this.changeStamp = new ChangeStamp(changeStamp.getOpprettetAv(), changeStamp.getOpprettetDato(),
					changeStamp.getEndretAv(), changeStamp.getEndretDato());
		}
		return this;
	}

	public T buildAndPersist(EntityManager entityManager) {
		if (MDC.get(Constants.USER_ID) == null) {
			MDC.put(Constants.USER_ID, "builderUserId");
		}

		T objectToPersist = build();
		entityManager.persist(objectToPersist);
		entityManager.flush();
		// refresh from db to apply annotations, such as @OrderBy
		entityManager.refresh(objectToPersist);
		return objectToPersist;
	}
}
