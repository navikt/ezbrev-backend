package no.nav.ezbrev.domain;


import no.nav.ezbrev.domain.auxillary.AbstractDomainObject;
import no.nav.ezbrev.domain.auxillary.ChangeStamp;
import org.hibernate.Interceptor;
import org.hibernate.type.Type;
import org.slf4j.MDC;

import static no.nav.ezbrev.domain.Constants.USER_ID;

/**
 * Interceptor that handles domain objects' changestamp.
 */
public class ChangeStampInterceptor implements Interceptor {

	@Override
	public boolean onFlushDirty(Object entity, Object id, Object[] currentState, Object[] previousState, String[] propertyNames, Type[] types) {
		return updateChangeStamp(entity, currentState, types);
	}

	@Override
	public boolean onPersist(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
		return createChangeStamp(entity, state, types);
	}

	private static boolean updateChangeStamp(final Object entity, final Object[] currentState, final Type[] types) {
		if (entity instanceof AbstractDomainObject) {
			for (int i = 0; i < currentState.length; i++) {
				Type type = types[i];
				if (type.getReturnedClass().equals(ChangeStamp.class)) {
					ChangeStamp current = (ChangeStamp) currentState[i];
					if (current == null) {
						throw new UnsupportedOperationException("No ChangeStamp to update");
					}
					current.updatedBy(getUserId());
					return true;
				}
			}
		}
		return false;
	}

	private static boolean createChangeStamp(final Object entity, final Object[] state, final Type[] types) {
		if (entity instanceof AbstractDomainObject) {
			for (int i = 0; i < state.length; i++) {
				Type type = types[i];
				if (type.getReturnedClass().equals(ChangeStamp.class)) {
					state[i] = new ChangeStamp(getUserId());
					return true;
				}
			}
		}
		return false;
	}

	private static String getUserId() {
		return MDC.get(USER_ID);
	}

}
