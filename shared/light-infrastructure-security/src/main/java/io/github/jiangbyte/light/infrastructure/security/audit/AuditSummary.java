package io.github.jiangbyte.light.infrastructure.security.audit;

import cn.hutool.core.util.StrUtil;

/**
 * 操作审计摘要槽（对齐 gozero audit.SetSummary / GetSummary）。
 *
 * <p>业务逻辑在请求线程内写入人类可读摘要，操作审计切面在请求结束后读取作为 oper_log.message；无摘要时回落到包络 message。 以 ThreadLocal
 * 承载，切面在每次请求开始时清空，避免线程复用串味。
 */
public final class AuditSummary {

    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private AuditSummary() {
    }

    /**
     * 写入操作摘要；空串视为清除。
     */
    public static void set(String summary) {
        if (StrUtil.isBlank(summary)) {
            HOLDER.remove();
            return;
        }
        HOLDER.set(summary.trim());
    }

    /**
     * 读取操作摘要；未写入返回空串。
     */
    public static String get() {
        String value = HOLDER.get();
        return value == null ? "" : value;
    }

    /**
     * 清空摘要（请求开始/结束时调用，避免线程池串味）。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
