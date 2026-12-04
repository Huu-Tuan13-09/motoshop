package com.motoshop.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Cau hinh Cache tap trung ho tro TTL va eviction:
 * - Production/MySQL: RedisCacheManager voi TTL rieng theo tung vung du lieu.
 * - Dev/Test (khi khong bat Redis): CaffeineCacheManager co TTL va gioi han kich thuoc.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_CATALOG_SEARCH = "catalog:search";
    public static final String CACHE_CATALOG_DETAIL = "catalog:detail";
    public static final String CACHE_CATALOG_TREE = "catalog:tree";
    public static final String CACHE_CATALOG_BRANDS = "catalog:brands";
    public static final String CACHE_CATALOG_COLORS = "catalog:colors";
    public static final String CACHE_HOME_SUMMARY = "home:summary";

    @Bean
    @ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis")
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(mapper);

        RedisCacheConfiguration baseConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));

        Map<String, RedisCacheConfiguration> perCacheTtl = Map.of(
                CACHE_CATALOG_SEARCH, baseConfig.entryTtl(Duration.ofMinutes(5)),
                CACHE_CATALOG_DETAIL, baseConfig.entryTtl(Duration.ofMinutes(10)),
                CACHE_CATALOG_TREE, baseConfig.entryTtl(Duration.ofMinutes(30)),
                CACHE_CATALOG_BRANDS, baseConfig.entryTtl(Duration.ofMinutes(30)),
                CACHE_CATALOG_COLORS, baseConfig.entryTtl(Duration.ofMinutes(30)),
                CACHE_HOME_SUMMARY, baseConfig.entryTtl(Duration.ofMinutes(5))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(baseConfig)
                .withInitialCacheConfigurations(perCacheTtl)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "spring.cache.type", havingValue = "caffeine", matchIfMissing = true)
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                CACHE_CATALOG_SEARCH,
                CACHE_CATALOG_DETAIL,
                CACHE_CATALOG_TREE,
                CACHE_CATALOG_BRANDS,
                CACHE_CATALOG_COLORS,
                CACHE_HOME_SUMMARY
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(5, TimeUnit.MINUTES));
        return manager;
    }
}
