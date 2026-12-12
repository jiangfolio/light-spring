package io.github.jiangbyte.light.infrastructure.cache;

import io.github.jiangbyte.light.infrastructure.cache.caffeine.CaffeineCacheOperator;
import io.github.jiangbyte.light.infrastructure.cache.redis.RedisCacheOperator;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 缓存工厂：按需创建 Caffeine / Redis 实例（代码配置，不绑固定两级模式）。
 */
public final class Caches {

    private Caches() {
    }

    /**
     * 默认参数的本地 Caffeine 缓存。
     */
    public static CacheOperator caffeine() {
        return new CaffeineCacheOperator();
    }

    /**
     * 自定义容量与过期的本地 Caffeine 缓存。
     */
    public static CacheOperator caffeine(long maximumSize, Duration expireAfterWrite) {
        return CaffeineCacheOperator.of(maximumSize, expireAfterWrite);
    }

    /**
     * 基于已有 StringRedisTemplate 的 Redis 缓存。
     */
    public static CacheOperator redis(StringRedisTemplate redis) {
        return new RedisCacheOperator(redis);
    }
}
