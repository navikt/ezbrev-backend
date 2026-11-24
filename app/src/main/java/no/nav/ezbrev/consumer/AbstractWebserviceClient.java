package no.nav.ezbrev.consumer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;

import static java.time.temporal.ChronoUnit.MINUTES;

public abstract class AbstractWebserviceClient<T> {

	@Autowired
	protected MultiEnvironmentServiceLookup multiEnvironmentServiceLookup;

	private final LoadingCache<Environment, T> clients = CacheBuilder.newBuilder()
			.expireAfterWrite(Duration.of(10, MINUTES))
			.build(new CacheLoader<>() {
				@Override
				public T load(Environment env) throws Exception {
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
	protected abstract T createClient(Environment env) throws Exception;

	public T getClient(Environment env) {
		return clients.getUnchecked(env);
	}
}
