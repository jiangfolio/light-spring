package io.github.jiangbyte.light.system.infrastructure.adapter.port.audit;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditSupportPort;
import io.github.jiangbyte.light.system.infrastructure.support.AuditSupport;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 审计写入端口实现。
 */
@Component
@RequiredArgsConstructor
public class AuditSupportPort implements IAuditSupportPort {

    private final AuditSupport support;

    @Override
    public void writeLoginLog(long userId, String username, String result, String message) {
        support.writeLoginLog(userId, username, result, message);
    }

    @Override
    public void writeOperLog(
            long userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            long latencyMs,
            String result,
            String message) {
        support.writeOperLog(
                userId, username, module, action, method, path, reqBody, latencyMs, result, message);
    }

    @Override
    public IntegrityResult checkIntegrity(boolean loginTable, int limit) {
        AuditSupport.IntegrityResult r = support.checkIntegrity(loginTable, limit);
        return new IntegrityResult(r.ok(), r.checked(), r.message());
    }

    @Override
    public String resultName(String result) {
        return AuditSupport.resultName(result);
    }
}
