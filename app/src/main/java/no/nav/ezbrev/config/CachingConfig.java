package no.nav.ezbrev.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CachingConfig {

    public static final String BREVMALER_CACHENAME = "brevmaler";

    @Bean
    public CacheManager cacheManager (){
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(Arrays.asList(
                new CaffeineCache(BREVMALER_CACHENAME, Caffeine.newBuilder()
                        .expireAfterWrite(10, TimeUnit.MINUTES)
                        .recordStats()
                        .build())));
        return cacheManager;
    }

}
