package no.nav.ezbrev.consumer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import no.nav.ezbrev.consumer.fasit.FasitConsumer;
import no.nav.ezbrev.exception.EzbrevTechnicalException;

import javax.inject.Inject;
import java.util.concurrent.TimeUnit;

/**
 * Common superclass for WebserviceClients.
 * Contains logic for lazyloading and caching environment specific clients.
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
public abstract class AbstractWebserviceClient<T> {

	protected static final int TIMEOUT_MINUTES = 10;

	@Inject
	protected FasitConsumer fasitConsumer;

	private LoadingCache<String, T> clients = CacheBuilder.newBuilder()
			.expireAfterWrite(TIMEOUT_MINUTES, TimeUnit.MINUTES)
			.build(new CacheLoader<String, T>() {
				@Override
				public T load(String env) throws Exception {
					return createClient(env);
				}
			});

	/**
	 * Builder for client in an environment
	 *
	 * @param env the environment to target
	 * @return the client for given environment
	 * @throws Exception to avoid ugly code
	 */
	protected abstract T createClient(String env) throws Exception;

	public T getClient(String env) {
		return clients.getUnchecked(env);
	}
}
