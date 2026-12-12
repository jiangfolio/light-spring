package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.dto.AuditIntegrityCheckQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditIntegrityCheckResp;

/**
 * 审计完整性巡检用例契约。
 */
public interface IAuditIntegrityCase {

    /**
     * 抽检两张审计表近期哈希链。
     */
    AuditIntegrityCheckResp check(AuditIntegrityCheckQuery query);
}
