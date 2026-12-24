package io.github.jiangbyte.light.system.modular.audit.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.core.CurrentUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.common.core.util.TimeUtil;
import io.github.jiangbyte.light.common.web.CsvExporter;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperPageParam;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.system.modular.audit.service.AuditExportHandler;
import io.github.jiangbyte.light.system.modular.audit.service.AuditOperService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 操作审计接口：分页 + CSV 导出（导出需二次确认，不走 JSON 包络）。
 */
@Tag(name = "操作审计接口：分页 + CSV 导出（导出需二次确认，不走 JSON 包络）")
@RestController
@RequestMapping("/api/v1/audit/oper")
@RequiredArgsConstructor
@AuditLog(module = "审计")
public class AuditOperController {

    private final AuditOperService auditOperService;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;
    private final AuditExportHandler auditExportHandler;

    /**
     * 审计-操作日志分页。
     */
    @SaCheckPermission(value = "system:audit:oper_page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "分页查询",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "审计：分页查询失败：#{#safeError}")
    @Operation(summary = "审计-操作日志分页")
    @GetMapping("/page")
    public Result<Page<AuditOperResult>> page(AuditOperPageParam query, Page<AuditOperResult> page) {
        return Result.success(auditOperService.page(page, query));
    }

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    @SaCheckPermission(value = "system:audit:oper_export", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "导出",
            query = true,
            manual = true,
            category = AuditLog.Category.OPERATION,
            summary = "审计：导出",
            failSummary = "审计：导出失败：#{#safeError}")
    @Operation(summary = "审计-操作日志导出（CSV 流，需二次确认票据）")
    @GetMapping("/export")
    public void export(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "module", required = false) String module,
            @RequestParam(name = "result", required = false) String result,
            @RequestParam(name = "created_from", required = false) String createdFrom,
            @RequestParam(name = "created_to", required = false) String createdTo,
            HttpServletResponse response)
            throws IOException {
        AuditOperExportParam query = new AuditOperExportParam();
        query.setUsername(username);
        query.setModule(module);
        query.setResult(result);
        query.setCreatedFrom(createdFrom);
        query.setCreatedTo(createdTo);
        auditExportHandler.oper(query, response);
    }
}
