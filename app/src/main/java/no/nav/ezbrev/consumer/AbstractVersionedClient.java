package no.nav.ezbrev.consumer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.service.fasit.DokkatVersion;
import no.nav.ezbrev.service.fasit.DokprodVersion;
import no.nav.ezbrev.service.fasit.WebVersion;
import org.slf4j.MDC;

import java.util.concurrent.TimeUnit;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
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
		MDC.put(MDCConstants.CONSUMER_ID, "getWebservice");
		WebVersion version = getVersion();
		try {
			if (version instanceof DokkatVersion) {
				log.info(String.format("%s har moattt kall til å hente DOKKAT webservice  med env=%s og DokkatVersion=%s",
						MDC.get(MDCConstants.CONSUMER_ID), env, version));
				String dokkatWebservice = fasitConsumer.getDokkatWebservice(env, (DokkatVersion) version);
				log.info("Dokkat webservice return url med {}", dokkatWebservice);
				return dokkatWebservice;
			} else if (version instanceof DokprodVersion) {
				log.info(String.format("%s har moattt kall til å hente DOKPROD webservice  med env=%s og DokprodVersion=%s",
						MDC.get(MDCConstants.CONSUMER_ID), env, version));
				return fasitConsumer.getDokprodWebservice(env, (DokprodVersion) version);
			}
		} catch (IllegalStateException e) {
			log.warn(String.format("%s Fant ingen webservise for env:%s, version= %s",
					MDC.get(MDCConstants.CONSUMER_ID), env, version));
			throw new IllegalStateException(String.format("%s Fant ingen webservise for env:%s, version= %s",
					MDC.get(MDCConstants.CONSUMER_ID), env, version.toString()));
		}

		return null;
	}

	protected abstract WebVersion getVersion();

}
