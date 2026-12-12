package io.github.jiangbyte.light.system.domain.audit.model.valobj;

import cn.hutool.core.util.StrUtil;

/**
 * 审计结果码 → 展示名（纯函数，供领域/适配层复用）。
 */
public final class AuditResultNames {

    private AuditResultNames() {
    }

    public static String name(String result) {
        return switch (StrUtil.blankToDefault(result, "")) {
            case "success" -> "成功";
            case "fail" -> "失败";
            case "locked" -> "锁定";
            case "logout" -> "登出";
            default -> result;
        };
    }
}
