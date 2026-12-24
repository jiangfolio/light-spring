package io.github.jiangbyte.light.infrastructure.cache.caffeine;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.jiangbyte.light.infrastructure.cache.CacheOperator;

import java.time.Duration;
import java.util.Collection;
import java.util.Objects;

/**
 * 本地 Caffeine 缓存：容量/过期代码配置，不读 yaml。
 */
public final class CaffeineCacheOperator implements CacheOperator {

    private static final long DEFAULT_MAXIMUM_SIZE = 10_000L;
    private static final Duration DEFAULT_EXPIRE_AFTER_WRITE = Duration.ofMinutes(30);

    private final Cache<String, String> cache;

    public CaffeineCacheOperator() {
        this(DEFAULT_MAXIMUM_SIZE, DEFAULT_EXPIRE_AFTER_WRITE);
    }

    public CaffeineCacheOperator(long maximumSize, Duration expireAfterWrite) {
        if (maximumSize <= 0) {
            throw new IllegalArgumentException("maximumSize 必须为正");
        }
        Duration ttl =
                expireAfterWrite == null || expireAfterWrite.isZero() || expireAfterWrite.isNegative()
                        ? DEFAULT_EXPIRE_AFTER_WRITE
                        : expireAfterWrite;
        this.cache = Caffeine.newBuilder().maximumSize(maximumSize).expireAfterWrite(ttl).build();
    }

    /**
     * 按参数创建本地缓存实例。
     */
    public static CaffeineCacheOperator of(long maximumSize, Duration expireAfterWrite) {
        return new CaffeineCacheOperator(maximumSize, expireAfterWrite);
    }

    @Override
    public String get(String key) {
        return cache.getIfPresent(key);
    }

    @Override
    public void set(String key, String value) {
        Objects.requireNonNull(key, "key");
        if (value == null) {
            cache.invalidate(key);
            return;
        }
        cache.put(key, value);
    }

    @Override
    public void set(String key, String value, Duration ttl) {
        // Caffeine 过期在构建时统一设置；此处仍写入，忽略单键 TTL 差异
        set(key, value);
    }

    @Override
    public void delete(String key) {
        if (key != null) {
            cache.invalidate(key);
        }
    }

    @Override
    public void delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        cache.invalidateAll(keys);
    }

    @Override
    public void expire(String key, Duration ttl) {
        // 本地统一 expireAfterWrite，单键 expire 无独立时钟，忽略
    }

    @Override
    public long increment(String key) {
        Objects.requireNonNull(key, "key");
        // 1. 读当前值并解析；非法或缺失按 0
        String raw = cache.getIfPresent(key);
        long cur = 0L;
        if (raw != null && !raw.isBlank()) {
            try {
                cur = Long.parseLong(raw.trim());
            } catch (NumberFormatException ignored) {
                cur = 0L;
            }
        }
        // 2. 自增后写回
        long next = cur + 1;
        cache.put(key, Long.toString(next));
        return next;
    }
}
