package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.param.AuditIntegrityCheckParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditIntegrityCheckResult;

/**
 * 审计完整性巡检用例契约。
 */
public interface IAuditIntegrityCase {

    /**
     * 抽检两张审计表近期哈希链。
     */
    AuditIntegrityCheckResult check(AuditIntegrityCheckParam query);
}
