package io.github.jiangbyte.light.system.modular.audit.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.audit.param.AuditIntegrityCheckParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditIntegrityCheckResult;
import io.github.jiangbyte.light.system.modular.audit.service.AuditIntegrityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 审计完整性巡检接口。
 */
@Tag(name = "审计完整性巡检接口")
@RestController
@RequestMapping("/api/v1/audit/integrity")
@RequiredArgsConstructor
@AuditLog(module = "审计")
public class AuditIntegrityController {

    private final AuditIntegrityService auditIntegrityService;

    /**
     * 审计-审计完整性巡检。
     */
    @SaCheckPermission(value = "system:audit:integrity", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "check",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：check",
            failSummary = "审计：check失败：#{#safeError}")
    @Operation(summary = "审计-审计完整性巡检")
    @GetMapping("/check")
    public Result<AuditIntegrityCheckResult> check(AuditIntegrityCheckParam query) {
        return Result.success(auditIntegrityService.check(query));
    }
}
