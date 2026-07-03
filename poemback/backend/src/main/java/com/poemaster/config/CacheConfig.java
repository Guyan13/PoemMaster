package com.poemaster.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Spring Cache 配置。
 *
 * <p>启用声明式缓存（@Cacheable / @CacheEvict / @CachePut），
 * 统一序列化方式与 TTL，按 cache name 差异化过期时间。
 *
 * <p>TTL 策略（与 Architecture.md 对齐）：
 * <ul>
 *   <li>user — 30min</li>
 *   <li>poetry — 24h</li>
 *   <li>ranking — 5min</li>
 *   <li>search — 10min</li>
 *   <li>shop — 1h</li>
 *   <li>banner — 10min</li>
 *   <li>recommend — 1h</li>
 *   <li>default — 10min</li>
 * </ul>
 */
@Configuration
@EnableCaching
public class CacheConfig {

    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        ObjectMapper cacheMapper = objectMapper.copy();
        cacheMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(cacheMapper);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(DEFAULT_TTL)
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(stringSerializer))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> configMap = new HashMap<>();
        configMap.put("user", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        configMap.put("poetry", defaultConfig.entryTtl(Duration.ofHours(24)));
        configMap.put("ranking", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        configMap.put("search", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        configMap.put("shop", defaultConfig.entryTtl(Duration.ofHours(1)));
        configMap.put("banner", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        configMap.put("recommend", defaultConfig.entryTtl(Duration.ofHours(1)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(configMap)
                .transactionAware()
                .build();
    }
}
