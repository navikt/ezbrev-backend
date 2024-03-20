package no.nav.ezbrev.config.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Arrays;

import static java.util.concurrent.TimeUnit.DAYS;
import static java.util.concurrent.TimeUnit.MINUTES;
import static no.nav.ezbrev.config.cache.CacheConstants.TKAT020_CACHE;

@EnableCaching
@Configuration
public class CacheConfig {

	public static final String BREVMALER_CACHENAME = "brevmaler";

	@Bean
	@Primary
	public CacheManager cacheManager() {
		SimpleCacheManager cacheManager = new SimpleCacheManager();
		cacheManager.setCaches(Arrays.asList(
				new CaffeineCache(TKAT020_CACHE, Caffeine.newBuilder()
						.expireAfterWrite(2, DAYS)
						.recordStats()
						.build()),
				new CaffeineCache(BREVMALER_CACHENAME, Caffeine.newBuilder()
						.expireAfterWrite(10, MINUTES)
						.recordStats()
						.build())));
		return cacheManager;
	}

}