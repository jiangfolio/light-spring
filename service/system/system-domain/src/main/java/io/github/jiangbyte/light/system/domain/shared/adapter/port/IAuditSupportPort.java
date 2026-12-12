package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 审计写入端口：登录/操作日志与完整性校验。
 */
public interface IAuditSupportPort {

    void writeLoginLog(long userId, String username, String result, String message);

    void writeOperLog(
            long userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            long latencyMs,
            String result,
            String message);

    IntegrityResult checkIntegrity(boolean loginTable, int limit);

    String resultName(String result);

    record IntegrityResult(boolean ok, int checked, String message) {}
}
