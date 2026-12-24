package io.github.jiangbyte.light.portal.domain.audit.service;

import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;

/**
 * 审计领域服务：消息截断、链式哈希封链与外箱退避规则。
 */
public interface IAuditService {

    /**
     * 登录审计摘要最大字符数
     */
    int LOGIN_MESSAGE_MAX = 250;

    /**
     * 外箱请求摘要最大字符数
     */
    int REQ_BODY_MAX = 2000;

    /**
     * 外箱结果摘要最大字符数
     */
    int OUTBOX_MESSAGE_MAX = 500;

    /**
     * 外箱错误信息最大字符数
     */
    int OUTBOX_ERROR_MAX = 512;

    /**
     * 请求审计预览最大字符数
     */
    int PREVIEW_MAX_CHARS = 1800;

    /**
     * 外箱最大尝试次数
     */
    int MAX_ATTEMPTS = 10;

    /**
     * 空值转空串并按最大长度截断。
     */
    String truncate(String value, int maxLength);

    /**
     * 组装登录行链式哈希（V2 长度前缀）：写入 prevHash / hashVersion / rowHash。
     */
    void sealLogin(LoginLogEntity row, String prevHash);

    /**
     * 组装操作行链式哈希（V2 长度前缀）：写入 prevHash / hashVersion / rowHash。
     */
    void sealOper(OperLogEntity row, String prevHash);

    /**
     * 外箱指数退避秒数：1,2,4... 上限 300 秒。
     */
    long retryDelaySeconds(int attempts);

    /**
     * 是否走异步外箱（剥掉 api 与 vN 版本段后首段判定）。
     */
    static boolean shouldAsync(String path) {
        if (path == null) {
            return false;
        }
        for (String p : path.split("/")) {
            if (p.isEmpty() || "api".equals(p)) {
                continue;
            }
            if (p.length() >= 2 && p.charAt(0) == 'v' && p.chars().skip(1).allMatch(Character::isDigit)) {
                continue;
            }
            return switch (p) {
                case "notice", "file", "shortcut" -> true;
                default -> false;
            };
        }
        return false;
    }
}
