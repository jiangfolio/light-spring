package io.github.jiangbyte.light.shared.cache.appcfg;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.cache.CacheOperator;
import io.github.jiangbyte.light.shared.storage.StorageConfigSource;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

/**
 * 带代际短缓存的应用配置读取（system/portal 共用键空间）。写路径调用 {@link #invalidate()} 推进 gen，读侧立刻 miss 回源 DB。
 */
@Slf4j
public class AppConfigService implements StorageConfigSource {

    /**
     * 配置代际；Invalidate 时 INCR
     */
    public static final String GEN_KEY = "app:config:gen";

    /**
     * cacheKeyPrefix + gen → 全量启用配置 JSON
     */
    public static final String CACHE_KEY_PREFIX = "app:config:v:";

    /**
     * 兼容旧版单键缓存
     */
    public static final String LEGACY_CACHE_KEY = "app:config:legacy";

    private static final Duration DEFAULT_TTL = Duration.ofSeconds(60);

    private final CacheOperator cache;
    private final AppConfigLoader loader;
    /** 手工 JSON 与出入站一致，字段按下划线读写。 */
    private final ObjectMapper objectMapper =
            JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
    private final Duration cacheTtl;

    /**
     * 单飞锁：本实例内合并并发缓存未命中，避免击穿 DB。
     */
    private final Object reloadLock = new Object();

    public AppConfigService(CacheOperator cache, AppConfigLoader loader) {
        this(cache, loader, DEFAULT_TTL);
    }

    public AppConfigService(CacheOperator cache, AppConfigLoader loader, Duration cacheTtl) {
        this.cache = cache;
        this.loader = loader;
        this.cacheTtl =
                cacheTtl == null || cacheTtl.isZero() || cacheTtl.isNegative() ? DEFAULT_TTL : cacheTtl;
    }

    @Override
    public String getString(String key, String defaultValue) {
        Map<String, AppConfigItem> map = loadSafe();
        AppConfigItem item = map.get(key);
        //）
        if (item == null
                || item.getStatus() == null
                || item.getStatus() != 1
                || item.getConfigValue() == null
                || item.getConfigValue().isEmpty()) {
            return defaultValue;
        }
        return item.getConfigValue();
    }

    public int getInt(String key, int defaultValue) {
        String raw = getString(key, null);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public long getLong(String key, long defaultValue) {
        String raw = getString(key, null);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public boolean getBool(String key, boolean defaultValue) {
        String raw = getString(key, null);
        if (raw == null) {
            return defaultValue;
        }
        //）
        return "true".equals(raw) || "1".equals(raw);
    }

    /**
     * 按白名单从代际缓存批量取启用配置。
     */
    public Map<String, AppConfigItem> listByKeys(java.util.Collection<String> keys) {
        Map<String, AppConfigItem> all = loadSafe();
        Map<String, AppConfigItem> out = new LinkedHashMap<>();
        if (keys == null) {
            return out;
        }
        for (String key : keys) {
            AppConfigItem item = all.get(key);
            if (item != null && item.getStatus() != null && item.getStatus() == 1) {
                out.put(key, item);
            }
        }
        return out;
    }

    /**
     * 推进配置代际，使所有应用下次读取必 miss 并回源 DB。
     */
    public void invalidate() {
        // 1. 读当前 gen，便于清理旧缓存键
        long oldGen = currentGenSafe();
        // 2. 推进代际（原子）
        long next = cache.increment(GEN_KEY);
        if (next <= 0) {
            log.warn("appcfg invalidate: increment 返回 {}", next);
        }
        // 3. 清理旧键与遗留单键，缩短脏数据存活
        cache.delete(List.of(cacheKey(oldGen), LEGACY_CACHE_KEY));
    }

    private Map<String, AppConfigItem> loadSafe() {
        try {
            return load();
        } catch (Exception ex) {
            log.error("appcfg load failed, fallback empty: {}", ex.getMessage());
            return Collections.emptyMap();
        }
    }

    private Map<String, AppConfigItem> load() {
        // 1. 当前代际缓存
        long gen;
        try {
            gen = currentGen();
        } catch (Exception ex) {
            // 缓存异常时直接读库，避免阻断鉴权/限流等路径
            log.error("appcfg gen read: {}", ex.getMessage());
            return indexItems(loader.listEnabled());
        }
        String key = cacheKey(gen);
        String val = cache.get(key);
        if (StrUtil.isNotBlank(val)) {
            try {
                List<AppConfigItem> list = objectMapper.readValue(val, new TypeReference<>() {
                });
                return indexItems(list);
            } catch (Exception ex) {
                log.warn("appcfg cache decode failed, reload db: {}", ex.getMessage());
            }
        }
        // 2. miss：单飞回源（本实例内合并并发未命中），仅回写「仍是同一 gen」的键
        synchronized (reloadLock) {
            String again = cache.get(key);
            if (StrUtil.isNotBlank(again)) {
                try {
                    List<AppConfigItem> list = objectMapper.readValue(again, new TypeReference<>() {
                    });
                    return indexItems(list);
                } catch (Exception ex) {
                    log.warn("appcfg cache decode failed, reload db: {}", ex.getMessage());
                }
            }
            List<AppConfigItem> list = loader.listEnabled();
            try {
                String payload = objectMapper.writeValueAsString(list);
                long cur = currentGen();
                if (cur == gen) {
                    cache.set(key, payload, cacheTtl);
                }
            } catch (Exception ex) {
                log.warn("appcfg cache write skipped: {}", ex.getMessage());
            }
            return indexItems(list);
        }
    }

    private long currentGen() {
        String val = cache.get(GEN_KEY);
        if (StrUtil.isBlank(val)) {
            return 0L;
        }
        return Long.parseLong(val.trim());
    }

    private long currentGenSafe() {
        try {
            return currentGen();
        } catch (Exception ex) {
            return 0L;
        }
    }

    private static String cacheKey(long gen) {
        return CACHE_KEY_PREFIX + gen;
    }

    private static Map<String, AppConfigItem> indexItems(List<AppConfigItem> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, AppConfigItem> map = new LinkedHashMap<>(list.size());
        for (AppConfigItem item : list) {
            if (item != null && StrUtil.isNotBlank(item.getConfigKey())) {
                map.put(item.getConfigKey(), item);
            }
        }
        return map;
    }
}
