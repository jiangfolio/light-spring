package io.github.jiangbyte.light.infrastructure.cache;

import java.time.Duration;
import java.util.Collection;

/**
 * 缓存门面：Caffeine / Redis 各自实现本接口，业务按需注入或用 {@link Caches} 创建，不强制两级叠加。
 */
public interface CacheOperator {

    /**
     * 读取字符串；缺失返回 null。
     */
    String get(String key);

    /**
     * 写入字符串（无过期）。
     */
    void set(String key, String value);

    /**
     * 写入字符串并设置 TTL；ttl 为空或非正时等同 {@link #set}。
     */
    void set(String key, String value, Duration ttl);

    /**
     * 删除单个键。
     */
    void delete(String key);

    /**
     * 批量删除。
     */
    void delete(Collection<String> keys);

    /**
     * 仅刷新/设置过期；键不存在时实现可忽略。
     */
    void expire(String key, Duration ttl);

    /**
     * 原子自增；键不存在时从 0 开始。
     *
     * @return 自增后的值
     */
    long increment(String key);
}
