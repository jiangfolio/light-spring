package io.github.jiangbyte.light.infrastructure.cache.config;

import io.github.jiangbyte.light.infrastructure.cache.CacheOperator;
import io.github.jiangbyte.light.infrastructure.cache.caffeine.CaffeineCacheOperator;
import io.github.jiangbyte.light.infrastructure.cache.redis.RedisCacheOperator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 分别装配 Caffeine / Redis 两套 CacheOperator，业务按 Bean 名或 Qualifier 选用；不强制两级叠加。
 */
@AutoConfiguration(after = DataRedisAutoConfiguration.class)
public class CacheAutoConfiguration {

    public static final String CAFFEINE_CACHE_OPERATOR = "caffeineCacheOperator";
    public static final String REDIS_CACHE_OPERATOR = "redisCacheOperator";

    @Bean(name = CAFFEINE_CACHE_OPERATOR)
    @ConditionalOnMissingBean(name = CAFFEINE_CACHE_OPERATOR)
    public CacheOperator caffeineCacheOperator() {
        // 本地缓存：默认容量/过期写死在 CaffeineCacheOperator
        return new CaffeineCacheOperator();
    }

    @Bean(name = REDIS_CACHE_OPERATOR)
    @ConditionalOnClass(StringRedisTemplate.class)
    @ConditionalOnBean(StringRedisTemplate.class)
    @ConditionalOnMissingBean(name = REDIS_CACHE_OPERATOR)
    public CacheOperator redisCacheOperator(StringRedisTemplate stringRedisTemplate) {
        // 分布式缓存：沿用 spring.data.redis.*
        return new RedisCacheOperator(stringRedisTemplate);
    }
}
