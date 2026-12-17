package io.github.jiangbyte.light.portal.infrastructure.adapter.port.audit;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditSummary;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAuditPort;

import org.springframework.stereotype.Component;

/**
 * 操作审计摘要端口实现。
 */
@Component
public class AuditPort implements IAuditPort {

    @Override
    public void setSummary(String summary) {
        AuditSummary.set(summary);
    }
}
