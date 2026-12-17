package io.github.jiangbyte.light.system.trigger.http.audit;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.audit.IAuditIntegrityApi;
import io.github.jiangbyte.light.system.api.audit.param.AuditIntegrityCheckParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditIntegrityCheckResult;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditIntegrityCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 审计完整性巡检接口。
 */
@RestController
@RequestMapping("/api/v1/audit/integrity")
@RequiredArgsConstructor
@AuditLog(module = "审计")
public class AuditIntegrityController implements IAuditIntegrityApi {

    private final IAuditIntegrityCase auditIntegrityCase;

    /**
     * 审计-审计完整性巡检。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_INTEGRITY, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "check",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：check",
            failSummary = "审计：check失败：#{#safeError}")
    @GetMapping("/check")
    public ApiResponse<AuditIntegrityCheckResult> check(AuditIntegrityCheckParam query) {
        return ApiResponse.ok(auditIntegrityCase.check(query));
    }
}
