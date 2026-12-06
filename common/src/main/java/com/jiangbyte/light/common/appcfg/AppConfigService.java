package com.jiangbyte.light.common.appcfg;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jiangbyte.light.common.storage.StorageConfigSource;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 带 Redis 代际短缓存的应用配置读取（system/portal 共用键空间）。 写路径调用 {@link #invalidate()} 推进 gen，读侧立刻 miss 回源 DB。
 */
@Slf4j
public class AppConfigService implements StorageConfigSource {

  /** 配置代际；Invalidate 时 INCR */
  public static final String GEN_KEY = "config:app:gen";

  /** cacheKeyPrefix + gen → 全量启用配置 JSON */
  public static final String CACHE_KEY_PREFIX = "config:app:v:";

  /** 兼容旧版单键缓存 */
  public static final String LEGACY_CACHE_KEY = "config:app";

  private static final Duration DEFAULT_TTL = Duration.ofSeconds(60);

  private final StringRedisTemplate redis;
  private final AppConfigLoader loader;
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final Duration cacheTtl;

  public AppConfigService(StringRedisTemplate redis, AppConfigLoader loader) {
    this(redis, loader, DEFAULT_TTL);
  }

  public AppConfigService(StringRedisTemplate redis, AppConfigLoader loader, Duration cacheTtl) {
    this.redis = redis;
    this.loader = loader;
    this.cacheTtl =
        cacheTtl == null || cacheTtl.isZero() || cacheTtl.isNegative() ? DEFAULT_TTL : cacheTtl;
  }

  @Override
  public String getString(String key, String defaultValue) {
    Map<String, AppConfigItem> map = loadSafe();
    AppConfigItem item = map.get(key);
    if (item == null
        || item.getStatus() == null
        || item.getStatus() != 1
        || StrUtil.isBlank(item.getConfigValue())) {
      return defaultValue;
    }
    return item.getConfigValue().trim();
  }

  public int getInt(String key, int defaultValue) {
    String raw = getString(key, null);
    if (raw == null) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(raw);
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
      return Long.parseLong(raw);
    } catch (NumberFormatException ex) {
      return defaultValue;
    }
  }

  public boolean getBool(String key, boolean defaultValue) {
    String raw = getString(key, null);
    if (raw == null) {
      return defaultValue;
    }
    return "true".equalsIgnoreCase(raw) || "1".equals(raw);
  }

  /** 推进配置代际，使所有应用下次读取必 miss 并回源 DB。 */
  public void invalidate() {
    // 1. 读当前 gen，便于清理旧缓存键
    long oldGen = currentGenSafe();
    // 2. 推进代际（原子）
    Long next = redis.opsForValue().increment(GEN_KEY);
    if (next == null) {
      log.warn("appcfg invalidate: redis INCR 返回 null");
    }
    // 3. 清理旧键与遗留单键，缩短脏数据存活
    redis.delete(List.of(cacheKey(oldGen), LEGACY_CACHE_KEY));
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
      // Redis 异常时直接读库，避免阻断鉴权/限流等路径
      log.error("appcfg gen read: {}", ex.getMessage());
      return indexItems(loader.listEnabled());
    }
    String key = cacheKey(gen);
    String val = redis.opsForValue().get(key);
    if (StrUtil.isNotBlank(val)) {
      try {
        List<AppConfigItem> list = objectMapper.readValue(val, new TypeReference<>() {});
        return indexItems(list);
      } catch (Exception ex) {
        log.warn("appcfg cache decode failed, reload db: {}", ex.getMessage());
      }
    }
    // 2. miss：装载库内启用项；仅回写「仍是同一 gen」的键，避免覆盖更新后的新代际
    List<AppConfigItem> list = loader.listEnabled();
    try {
      String payload = objectMapper.writeValueAsString(list);
      long cur = currentGen();
      if (cur == gen) {
        redis.opsForValue().set(key, payload, cacheTtl);
      }
    } catch (Exception ex) {
      log.warn("appcfg cache write skipped: {}", ex.getMessage());
    }
    return indexItems(list);
  }

  private long currentGen() {
    String val = redis.opsForValue().get(GEN_KEY);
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
