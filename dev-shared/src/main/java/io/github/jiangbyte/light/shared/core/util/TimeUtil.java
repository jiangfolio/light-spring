package io.github.jiangbyte.light.shared.core.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 非 Jackson 边界的时间互转（query 字符串、审计哈希拼接、CSV 单元格等）。 HTTP JSON 请用 {@link LocalDateTime} 字段，由全局 Jackson
 * 配置序列化为 yyyy-MM-dd HH:mm:ss。
 */
public final class TimeUtil {

    public static final DateTimeFormatter STD = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TimeUtil() {
    }

    /**
     * LocalDateTime 转文案；null 返回空串。
     */
    public static String format(LocalDateTime time) {
        return time == null ? "" : STD.format(time);
    }

    /**
     * 文案转 LocalDateTime；空白返回 null。
     */
    public static LocalDateTime parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(raw.trim(), STD);
    }
}
