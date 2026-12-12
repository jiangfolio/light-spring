package io.github.jiangbyte.light.infrastructure.storage;

/**
 * 存储配置读取源（通常对接 sys_config 热缓存）。
 */
@FunctionalInterface
public interface StorageConfigSource {

    /**
     * 读取字符串配置；缺失时返回 defaultValue。
     */
    String getString(String key, String defaultValue);

    default int getInt(String key, int defaultValue) {
        String raw = getString(key, null);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    default long getLong(String key, long defaultValue) {
        String raw = getString(key, null);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    default boolean getBool(String key, boolean defaultValue) {
        String raw = getString(key, null);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        String value = raw.trim();
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }
}
