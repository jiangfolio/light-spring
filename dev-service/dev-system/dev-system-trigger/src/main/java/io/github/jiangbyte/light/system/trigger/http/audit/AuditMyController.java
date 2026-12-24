package io.github.jiangbyte.light.system.trigger.http.audit;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.audit.IAuditMyApi;
import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditMyCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 我的审计日志接口（登录即可看自己的）。
 */
@Tag(name = "我的审计日志接口（登录即可看自己的）")
@RestController
@RequestMapping("/api/v1/audit/my")
@RequiredArgsConstructor
@AuditLog(module = "审计")
public class AuditMyController implements IAuditMyApi {

    private final IAuditMyCase auditMyCase;

    /**
     * 审计-我的登录日志。
     */
    @Override
    @AuditLog(
            module = "审计",
            name = "分页查询",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "审计：分页查询失败：#{#safeError}")
    @Operation(summary = "审计-我的登录日志")
    @GetMapping("/login/page")
    public Result<Page<AuditLoginResult>> loginPage(
            AuditLoginMyPageParam query, Page<AuditLoginResult> page) {
        return Result.success(auditMyCase.loginPage(page, query));
    }

    /**
     * 审计-我的操作日志。
     */
    @Override
    @AuditLog(
            module = "审计",
            name = "分页查询",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "审计：分页查询失败：#{#safeError}")
    @Operation(summary = "审计-我的操作日志")
    @GetMapping("/oper/page")
    public Result<Page<AuditOperResult>> operPage(
            AuditOperMyPageParam query, Page<AuditOperResult> page) {
        return Result.success(auditMyCase.operPage(page, query));
    }
}
