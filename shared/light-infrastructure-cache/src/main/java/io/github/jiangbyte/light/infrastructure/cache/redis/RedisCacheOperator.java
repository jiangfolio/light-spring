package io.github.jiangbyte.light.infrastructure.cache.redis;

import io.github.jiangbyte.light.infrastructure.cache.CacheOperator;

import java.time.Duration;
import java.util.Collection;
import java.util.Objects;

import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Redis 缓存：连接与序列化沿用 spring.data.redis.*。
 */
public final class RedisCacheOperator implements CacheOperator {

    private final StringRedisTemplate redis;

    public RedisCacheOperator(StringRedisTemplate redis) {
        this.redis = Objects.requireNonNull(redis, "redis");
    }

    @Override
    public String get(String key) {
        return redis.opsForValue().get(key);
    }

    @Override
    public void set(String key, String value) {
        redis.opsForValue().set(key, value);
    }

    @Override
    public void set(String key, String value, Duration ttl) {
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            set(key, value);
            return;
        }
        redis.opsForValue().set(key, value, ttl);
    }

    @Override
    public void delete(String key) {
        redis.delete(key);
    }

    @Override
    public void delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        redis.delete(keys);
    }

    @Override
    public void expire(String key, Duration ttl) {
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            return;
        }
        redis.expire(key, ttl);
    }

    @Override
    public long increment(String key) {
        Long next = redis.opsForValue().increment(key);
        return next == null ? 0L : next;
    }
}
