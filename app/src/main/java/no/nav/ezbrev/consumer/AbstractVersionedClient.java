package no.nav.ezbrev.consumer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.ezbrev.service.fasit.WebVersion;

import java.util.concurrent.TimeUnit;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public abstract class AbstractVersionedClient<T> extends AbstractWebserviceClient<T> implements VersionedClient {

	private LoadingCache<String, Boolean> isActiveCache = CacheBuilder.newBuilder()
			.expireAfterWrite(TIMEOUT_MINUTES, TimeUnit.MINUTES)
			.build(new CacheLoader<String, Boolean>() {
				@Override
				public Boolean load(String env) throws Exception {
					return isActive0(env);
				}
			});

	public boolean isActive(String env) {
		return isActiveCache.getUnchecked(env);
	}

	private boolean isActive0(String env) {
		try {
			getWebservice(env);
		} catch (IllegalArgumentException e) {
			// not the prettiest api, we cache locally as the api does not cache pdfErrorCount
			if (!e.getMessage().contains("Not found")) {
				throw e;
			}
			return false;
		}
		return true;
	}

	protected String getWebservice(String env) {
		WebVersion version = getVersion();
		if (version instanceof DokkatVersion) {
			return fasitConsumer.getDokkatWebservice(env, (DokkatVersion) version);
		} else if (version instanceof DokprodVersion) {
			return fasitConsumer.getDokprodWebservice(env, (DokprodVersion) version);
		}
		throw new IllegalStateException(String.format("no webservice defined for env:%s,  %s %s", env,version.getClass(), version.toString()));
	}

	protected abstract WebVersion getVersion();

}
