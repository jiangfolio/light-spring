package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.shared.storage.FileTypeValidator;

import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 配置值校验与脱敏。
 */
@Component
@RequiredArgsConstructor
public class ConfigValidator {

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

    private final AppConfigSupport appConfig;

    /**
     * 本地调试：允许 http 的 public_base_url。
     */
    @org.springframework.beans.factory.annotation.Value(
            "${app.storage.allow-insecure-public-url:false}")
    private boolean allowInsecurePublicUrl;

    /**
     * 是否密钥类配置。
     */
    public static boolean isSecretConfigKey(String key) {
        return key != null && SECRET_KEYS.contains(key.trim());
    }

    /**
     * 是否需存储安全二次确认的键。
     */
    public static boolean needsStorageSecurityReauth(java.util.List<String> keys) {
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

    /**
     * 按 value_type 校验单值。
     */
    public static void validateValue(String valueType, String value) {
        String type = StrUtil.blankToDefault(valueType, "");
        switch (type) {
            case "int" -> {
                try {
                    Integer.parseInt(value);
                } catch (NumberFormatException ex) {
                    throw BizException.badRequest("配置值须为整数");
                }
            }
            case "bool" -> {
                if (!"true".equals(value)
                        && !"false".equals(value)
                        && !"1".equals(value)
                        && !"0".equals(value)) {
                    throw BizException.badRequest("配置值须为布尔值");
                }
            }
            case "string", "json", "" -> {
                // 允许任意文本
            }
            default -> throw BizException.badRequest("不支持的配置值类型");
        }
    }

    /**
     * 按 key 校验整数边界。
     */
    public static void validateBounds(String key, String valueType, String value) {
        if (!"int".equals(StrUtil.blankToDefault(valueType, ""))) {
            return;
        }
        int n;
        try {
            n = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw BizException.badRequest("配置值须为整数");
        }
        switch (StrUtil.blankToDefault(key, "")) {
            case "auth.token_ttl_seconds" -> bound(n, 60, 604800, "会话有效期须在 60～604800 秒");
            case "auth.idle_timeout_seconds" -> bound(n, 0, 86400, "空闲超时须在 0～86400 秒（0 表示关闭）");
            case "auth.max_concurrent_sessions" -> bound(n, 0, 50, "并发会话上限须在 0～50（0 表示不限制）");
            case "auth.max_fail_attempts" -> bound(n, 1, 20, "失败锁定阈值须在 1～20");
            case "auth.lock_minutes" -> bound(n, 1, 1440, "锁定时长须在 1～1440 分钟");
            case "auth.password_min_len" -> bound(n, 6, 64, "密码最小长度须在 6～64");
            case "auth.password_expire_days" -> bound(n, 0, 3650, "密码过期天数须在 0～3650");
            case "auth.password_history_count" -> bound(n, 0, 24, "历史密码条数须在 0～24");
            case "captcha.ttl_seconds" -> bound(n, 30, 600, "验证码有效期须在 30～600 秒");
            case "captcha.length" -> bound(n, 4, 8, "验证码位数须在 4～8");
            case "otp.email_ttl_seconds" -> bound(n, 60, 1800, "邮件验证码有效期须在 60～1800 秒");
            case "otp.email_length" -> bound(n, 4, 8, "邮件验证码位数须在 4～8");
            case "otp.send_interval_seconds" -> bound(n, 10, 600, "发码间隔须在 10～600 秒");
            case "ratelimit.period_seconds" -> bound(n, 1, 3600, "限流周期须在 1～3600 秒");
            case "ratelimit.b.login_quota",
                 "ratelimit.b.captcha_quota",
                 "ratelimit.b.public_key_quota",
                 "ratelimit.c.login_quota",
                 "ratelimit.c.captcha_quota",
                 "ratelimit.c.public_key_quota" -> bound(n, 1, 10000, "限流配额须在 1～10000");
            case "storage.chunk_size_bytes" -> bound(n, 1024, 64 << 20, "分片大小须在 1KiB～64MiB");
            case "storage.max_object_bytes" -> bound(n, 1024, 1 << 30 << 10, "对象大小上限不合法");
            case "storage.upload_expire_seconds" -> bound(n, 60, 604800, "上传过期须在 60～604800 秒");
            case "storage.s3.presign_expire_seconds" -> bound(n, 60, 86400, "预签名过期须在 60～86400 秒");
            case "mail.port" -> bound(n, 1, 65535, "邮件端口须在 1～65535");
            default -> {
                // 无边界约束
            }
        }
    }

    /**
     * 校验枚举型 string 配置。
     */
    public static void validateEnums(String key, String value) {
        switch (StrUtil.blankToDefault(key, "")) {
            case "storage.provider" -> {
                if (!"local".equals(value) && !"s3".equals(value)) {
                    throw BizException.badRequest("storage.provider 须为 local 或 s3");
                }
            }
            case "storage.access_mode" -> {
                if (!"private".equals(value) && !"public".equals(value)) {
                    throw BizException.badRequest("storage.access_mode 须为 private 或 public");
                }
            }
            case "storage.allowed_extensions" -> FileTypeValidator.validateAllowedExtensionsConfig(value);
            case "mail.mode" -> {
                if (!"stub".equals(value) && !"smtp".equals(value)) {
                    throw BizException.badRequest("mail.mode 须为 stub 或 smtp");
                }
            }
            default -> {
                // 非枚举键
            }
        }
    }

    /**
     * public 模式须有 https public_base_url（本次提交优先，缺省读库）。
     */
    public void validateStorageAccessMode(Map<String, String> submitted) {
        String mode =
                submitted.getOrDefault(
                        "storage.access_mode", appConfig.get("storage.access_mode", "private"));
        String base =
                submitted.getOrDefault(
                        "storage.public_base_url", appConfig.get("storage.public_base_url", ""));
        String b = StrUtil.blankToDefault(base, "").trim();
        if ("public".equalsIgnoreCase(StrUtil.blankToDefault(mode, "private"))) {
            if (b.isEmpty()) {
                throw BizException.badRequest("AccessMode=public 时须填写 public_base_url");
            }
            String lower = b.toLowerCase(java.util.Locale.ROOT);
            if (!lower.startsWith("https://")
                    && !(allowInsecurePublicUrl && lower.startsWith("http://"))) {
                throw BizException.badRequest("public_base_url 须为 https（本地调试可开 allow-insecure-public-url）");
            }
        }
    }

    /**
     * local 须 root；s3 须 AK/SK（本次提交优先，缺省读库）。
     */
    public void validateStorageProviderSecrets(Map<String, String> submitted) {
        String provider =
                submitted.getOrDefault("storage.provider", appConfig.get("storage.provider", "local"));
        String root =
                submitted.getOrDefault(
                        "storage.local.root", appConfig.get("storage.local.root", "./data/storage"));
        String ak = submitted.get("storage.s3.access_key");
        if (StrUtil.isBlank(ak)) {
            ak = appConfig.get("storage.s3.access_key", "");
        }
        String sk = submitted.get("storage.s3.secret_key");
        if (StrUtil.isBlank(sk)) {
            sk = appConfig.get("storage.s3.secret_key", "");
        }
        if (StrUtil.isBlank(root)) {
            throw BizException.badRequest("storage.local.root 不能为空");
        }
        if ("s3".equals(StrUtil.blankToDefault(provider, "local"))) {
            if (StrUtil.isBlank(ak) || StrUtil.isBlank(sk)) {
                throw BizException.badRequest("provider=s3 时须填写 access_key 与 secret_key");
            }
        }
    }

    /**
     * 空闲超时不得超过绝对会话有效期（本次提交优先，缺省读库）。
     */
    public void validateIdleVsTokenTTL(Map<String, String> submitted) {
        int tokenTTL =
                parseInt(
                        submitted.get("auth.token_ttl_seconds"),
                        appConfig.getInt("auth.token_ttl_seconds", 86400));
        int idle =
                parseInt(
                        submitted.get("auth.idle_timeout_seconds"),
                        appConfig.getInt("auth.idle_timeout_seconds", 1800));
        if (idle > 0 && tokenTTL > 0 && idle > tokenTTL) {
            throw BizException.badRequest("空闲超时不能大于会话有效期");
        }
    }

    private static void bound(int n, int min, int max, String message) {
        if (n < min || n > max) {
            throw BizException.badRequest(message);
        }
    }

    private static int parseInt(String raw, int fallback) {
        if (StrUtil.isBlank(raw)) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
