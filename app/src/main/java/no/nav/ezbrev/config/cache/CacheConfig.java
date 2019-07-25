package no.nav.ezbrev.config.cache;


import static de.redsix.pdfcompare.DiffImage.color;
import static no.nav.ezbrev.config.cache.CacheConstants.TKAT020_CACHE;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@EnableCaching
@Configuration
public class CacheConfig {

	public static final String BREVMALER_CACHENAME = "brevmaler";
	public static final String USER_CACHE ="userCache";

	@Bean
	@Primary
	public CacheManager cacheManager() {
		SimpleCacheManager cacheManager = new SimpleCacheManager();
		cacheManager.setCaches(Arrays.asList(
				new CaffeineCache(USER_CACHE,Caffeine.newBuilder()
						.expireAfterWrite(8,TimeUnit.HOURS)
						.maximumSize(10000)
						.build()),
				new CaffeineCache(TKAT020_CACHE, Caffeine.newBuilder()
						.expireAfterWrite(2, TimeUnit.DAYS)
						.recordStats()
						.build()),
				new CaffeineCache(BREVMALER_CACHENAME, Caffeine.newBuilder()
						.expireAfterWrite(10, TimeUnit.MINUTES)
						.recordStats()
						.build())));
		return cacheManager;
	}


}

