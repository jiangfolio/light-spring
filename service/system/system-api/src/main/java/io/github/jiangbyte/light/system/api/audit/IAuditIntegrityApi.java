package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.param.AuditIntegrityCheckParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditIntegrityCheckResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 审计完整性巡检 HTTP 契约。
 */
public interface IAuditIntegrityApi {

    /**
     * 审计-审计完整性巡检。
     */
    ApiResponse<AuditIntegrityCheckResult> check(AuditIntegrityCheckParam query);
}
