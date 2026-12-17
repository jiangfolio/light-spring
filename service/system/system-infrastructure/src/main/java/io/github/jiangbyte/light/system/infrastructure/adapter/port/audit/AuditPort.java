package io.github.jiangbyte.light.system.infrastructure.adapter.port.audit;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditSummary;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;

import org.springframework.stereotype.Component;

/**
 * 操作审计摘要端口实现：委托安全模块的线程内摘要槽。
 */
@Component
public class AuditPort implements IAuditPort {

    @Override
    public void setSummary(String summary) {
        AuditSummary.set(summary);
    }

    @Override
    public String getSummary() {
        return AuditSummary.get();
    }

    @Override
    public void clear() {
        AuditSummary.clear();
    }
}
