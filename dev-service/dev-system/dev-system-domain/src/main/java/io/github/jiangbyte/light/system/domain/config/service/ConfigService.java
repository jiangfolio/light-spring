package io.github.jiangbyte.light.system.domain.config.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.core.exception.BizException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * 系统配置领域服务实现：配置键分组不变量、敏感键规则与值校验。
 *
 * <p>校验规则与配置初始化 SQL / 前端约定保持一致；领域层不依赖基础设施校验器。
 */
@Service
public class ConfigService implements IConfigService {

    /**
     * 公开配置白名单（前端 /config/public 允许读取的键）。
     */
    private static final List<String> PUBLIC_KEYS =
            List.of(
                    "auth.password_min_len",
                    "auth.password_complexity_enabled",
                    "auth.password_expire_days",
                    "captcha.length",
                    "auth.idle_timeout_seconds",
                    "otp.email_length");

    /**
     * 网络安全配置分组（安全配置页专用的非存储分组）。
     */
    private static final List<String> SECURITY_GROUPS =
            List.of("auth", "captcha", "otp", "audit", "ratelimit");

    /**
     * 通用配置页允许按 group_name 点名的非安全分组。
     */
    private static final List<String> GENERAL_NAMED_GROUPS = List.of("storage", "mail");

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

    /**
     * storage.allowed_extensions 的缺省扩展名集合。
     */
    private static final String DEFAULT_ALLOWED_EXTENSIONS =
            "jpg,jpeg,png,gif,webp,bmp,pdf,txt,csv,doc,docx,xls,xlsx,ppt,pptx,zip,7z,mp3,mp4";

    @Override
    public List<String> publicKeys() {
        return PUBLIC_KEYS;
    }

    @Override
    public List<String> securityGroups() {
        return SECURITY_GROUPS;
    }

    @Override
    public List<String> generalNamedGroups() {
        return GENERAL_NAMED_GROUPS;
    }

    @Override
    public boolean isSecurityGroup(String groupName) {
        return groupName != null && SECURITY_GROUPS.contains(groupName);
    }

    @Override
    public boolean isGeneralNamedGroup(String groupName) {
        return groupName != null && GENERAL_NAMED_GROUPS.contains(groupName);
    }

    @Override
    public boolean isSecretConfigKey(String configKey) {
        return configKey != null && SECRET_KEYS.contains(configKey.trim());
    }

    @Override
    public boolean needsStorageSecurityReauth(List<String> keys) {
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

    @Override
    public void validateValue(String valueType, String value) {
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

    @Override
    public void validateBounds(String configKey, String valueType, String value) {
        if (!"int".equals(StrUtil.blankToDefault(valueType, ""))) {
            return;
        }
        int n;
        try {
            n = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw BizException.badRequest("配置值须为整数");
        }
        switch (StrUtil.blankToDefault(configKey, "")) {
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

    @Override
    public void validateEnums(String configKey, String value) {
        switch (StrUtil.blankToDefault(configKey, "")) {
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
            case "storage.allowed_extensions" -> validateAllowedExtensionsConfig(value);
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
     * 校验 storage.allowed_extensions：禁止空值、禁止用 {@code *} 放开全部，扩展名仅字母/数字且不超过 16 字符。
     */
    private static void validateAllowedExtensionsConfig(String raw) {
        // 1. 空值直接拒绝（不回落默认，要求显式配置）
        String text = StrUtil.trimToEmpty(raw);
        if (StrUtil.isBlank(text)) {
            throw BizException.badRequest("允许的文件类型不能为空");
        }
        // 2. 解析并拒绝 * 放开全部
        ParsedAllow allow = parseAllowed(text);
        if (allow.allowAll) {
            throw BizException.badRequest("不允许使用 * 放开全部扩展名");
        }
        if (allow.set.isEmpty()) {
            throw BizException.badRequest("允许的文件类型无效");
        }
        // 3. 逐项校验字符集与长度
        for (String ext : allow.set) {
            for (int i = 0; i < ext.length(); i++) {
                char c = ext.charAt(i);
                if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))) {
                    throw BizException.badRequest("扩展名仅允许字母与数字：" + ext);
                }
            }
            if (ext.length() > 16) {
                throw BizException.badRequest("扩展名过长：" + ext);
            }
        }
    }

    private static ParsedAllow parseAllowed(String raw) {
        String text = StrUtil.blankToDefault(raw, DEFAULT_ALLOWED_EXTENSIONS).trim();
        if (StrUtil.isBlank(text)) {
            text = DEFAULT_ALLOWED_EXTENSIONS;
        }
        Set<String> set = new HashSet<>();
        for (String part : text.split("[,;\\s]+")) {
            String ext = normalizeExt(part);
            if (ext.isEmpty()) {
                continue;
            }
            if ("*".equals(ext)) {
                return new ParsedAllow(true, Set.of());
            }
            set.add(ext);
        }
        if (set.isEmpty()) {
            set =
                    Arrays.stream(DEFAULT_ALLOWED_EXTENSIONS.split(","))
                            .map(ConfigService::normalizeExt)
                            .filter(StrUtil::isNotBlank)
                            .collect(Collectors.toSet());
        }
        return new ParsedAllow(false, set);
    }

    private static String normalizeExt(String value) {
        String ext = StrUtil.blankToDefault(value, "").trim().toLowerCase(Locale.ROOT);
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return ext;
    }

    private static void bound(int n, int min, int max, String message) {
        if (n < min || n > max) {
            throw BizException.badRequest(message);
        }
    }

    private record ParsedAllow(boolean allowAll, Set<String> set) {
    }
}
