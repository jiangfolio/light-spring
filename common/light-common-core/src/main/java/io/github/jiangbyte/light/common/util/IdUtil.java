package io.github.jiangbyte.light.common.util;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.exception.BizException;

import java.util.List;

/**
 * 出入站数字字符串解析：站内转数值类型。 合并原 system Numbers / 部分 IdUtil 能力。
 */
public final class IdUtil {

    private IdUtil() {
    }

    /**
     * Long → 数字字符串；null 安全。
     */
    public static String toStr(Long id) {
        return id == null ? null : String.valueOf(id);
    }

    /**
     * 解析必填 long（空串即非法）；负值拒绝。
     */
    public static long requireLong(String raw, String field) {
        if (StrUtil.isBlank(raw)) {
            throw BizException.badRequest(field + " 不能为空");
        }
        try {
            long value = Long.parseLong(raw.trim());
            if (value < 0) {
                throw BizException.badRequest(field + " 无效");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw BizException.badRequest(field + " 无效");
        }
    }

    /**
     * 解析 long；空白返回默认值。
     */
    public static long toLong(String raw, String field, long def) {
        if (StrUtil.isBlank(raw)) {
            return def;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            throw BizException.badRequest(field + " 无效");
        }
    }

    /**
     * 解析必填 int。
     */
    public static int requireInt(String value, String field) {
        if (StrUtil.isBlank(value)) {
            throw BizException.badRequest(field + " 不能为空");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw BizException.badRequest(field + " 无效");
        }
    }

    /**
     * 解析 int；空白返回默认值。
     */
    public static int toInt(String raw, String field, int def) {
        if (StrUtil.isBlank(raw)) {
            return def;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw BizException.badRequest(field + " 无效");
        }
    }

    /**
     * 同 {@link #toInt(String, String, int)}。
     */
    public static int optionalInt(String value, String field, int defaultValue) {
        return toInt(value, field, defaultValue);
    }

    /**
     * 批量 ID 入参解析：去重、非法即拒、上限 cap（防超大请求）。
     */
    public static List<Long> parseIds(List<String> raw, int cap) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        return raw.stream().map(item -> requireLong(item, "ids")).distinct().limit(cap).toList();
    }
}
