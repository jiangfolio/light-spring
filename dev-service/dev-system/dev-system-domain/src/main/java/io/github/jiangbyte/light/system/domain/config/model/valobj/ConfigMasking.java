package io.github.jiangbyte.light.system.domain.config.model.valobj;

import cn.hutool.core.util.StrUtil;

import java.util.List;
import java.util.Set;

/**
 * 配置密钥识别与脱敏（纯函数，供领域/适配层复用）。
 */
public final class ConfigMasking {

    /**
     * 只读脱敏、写空=保持的密钥类配置键。
     */
    private static final Set<String> SECRET_KEYS =
            Set.of("storage.s3.access_key", "storage.s3.secret_key", "mail.password");

    /**
     * 变更存储安全相关键须二次确认。
     */
    private static final Set<String> STORAGE_REAUTH_KEYS =
            Set.of("storage.access_mode", "storage.allowed_extensions", "storage.public_base_url");

    private ConfigMasking() {
    }

    public static boolean isSecretConfigKey(String key) {
        return key != null && SECRET_KEYS.contains(key.trim());
    }

    public static boolean needsStorageSecurityReauth(List<String> keys) {
        if (keys == null) {
            return false;
        }
        for (String key : keys) {
            if (key != null && STORAGE_REAUTH_KEYS.contains(key.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 掩码保留末尾 keep 位。
     */
    public static String maskTail(String raw, int keep) {
        String v = StrUtil.blankToDefault(raw, "").trim();
        if (v.isEmpty()) {
            return "";
        }
        if (keep < 0) {
            keep = 0;
        }
        if (v.length() <= keep) {
            return "****";
        }
        return "****" + v.substring(v.length() - keep);
    }
}
