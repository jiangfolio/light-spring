package io.github.jiangbyte.light.portal.infrastructure.adapter.port.audit;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditHash;
import io.github.jiangbyte.light.portal.domain.audit.adapter.port.IAuditHashPort;

import org.springframework.stereotype.Component;

/**
 * 审计链哈希端口实现：委托 light-infrastructure-security 的 SM3 算法。
 */
@Component
public class AuditHashAdapter implements IAuditHashPort {

    @Override
    public String loginV2(
            String userId,
            String username,
            String ip,
            String userAgent,
            String result,
            String message,
            String prevHash) {
        return AuditHash.loginV2(userId, username, ip, userAgent, result, message, prevHash);
    }

    @Override
    public String operV2(
            String userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            String ip,
            String latencyMs,
            String result,
            String message,
            String prevHash) {
        return AuditHash.operV2(
                userId,
                username,
                module,
                action,
                method,
                path,
                reqBody,
                ip,
                latencyMs,
                result,
                message,
                prevHash);
    }
}
