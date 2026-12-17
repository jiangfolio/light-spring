package io.github.jiangbyte.light.system.modular.audit.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.util.TimeUtil;
import io.github.jiangbyte.light.common.web.CsvExporter;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginPageParam;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.system.modular.audit.service.AuditExportHandler;
import io.github.jiangbyte.light.system.modular.audit.service.AuditLoginService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录审计接口：分页 + CSV 导出（导出需二次确认，不走 JSON 包络）。
 */
@RestController
@RequestMapping("/api/v1/audit/login")
@RequiredArgsConstructor
@AuditLog(module = "审计")
public class AuditLoginController {

    private final AuditLoginService auditLoginService;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;
    private final AuditExportHandler auditExportHandler;

    /**
     * 审计-登录日志分页。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_LOGIN_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "分页查询",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "审计：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "审计：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<AuditLoginResult>> page(AuditLoginPageParam query, Page<AuditLoginResult> page) {
        return ApiResponse.ok(auditLoginService.page(page, query));
    }

    /**
     * 审计-登录日志导出（CSV 流，需二次确认票据）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_LOGIN_EXPORT, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "审计",
            name = "导出",
            query = true,
            manual = true,
            category = AuditLog.Category.OPERATION,
            summary = "审计：导出",
            failSummary = "审计：导出失败：#{#safeError}")
    @GetMapping("/export")
    public void export(AuditLoginExportParam query, HttpServletResponse response) throws IOException {
        auditExportHandler.login(query, response);
    }
}
