package io.github.jiangbyte.light.system.modular.audit.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.util.TimeUtil;
import io.github.jiangbyte.light.common.web.CsvExporter;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.audit.convert.AuditLoginConvert;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditLoginExportQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditLoginPageQuery;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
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
public class AuditLoginController {

    private final AuditLoginService auditLoginService;
    private final AuditLoginConvert auditLoginConvert;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;
    private final AuditSupport auditSupport;

    /**
     * 审计-登录日志分页。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_LOGIN_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<AuditLoginItem>> page(AuditLoginPageQuery query) {
        return ApiResponse.ok(auditLoginService.page(query));
    }

    /**
     * 审计-登录日志导出（CSV 流，需二次确认票据）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_LOGIN_EXPORT, type = "system")
    @GetMapping("/export")
    public void export(AuditLoginExportQuery query, HttpServletResponse response) throws IOException {
        // 1. 二次确认票据（一次性）
        reauthSupport.require(CurrentUser.userId());
        // 2. 拉取有界导出行
        List<SysLoginLog> rows = auditLoginService.exportRows(query);
        // 3. 组装 CSV（含结果名映射）
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (SysLoginLog row : rows) {
            AuditLoginItem item = auditLoginConvert.toItem(row);
            lines.add(
                    List.of(
                            item.getId(),
                            item.getUserId(),
                            item.getUsername(),
                            item.getIp(),
                            item.getUserAgent(),
                            item.getResult(),
                            item.getMessage(),
                            TimeUtil.format(item.getCreatedAt())));
        }
        csvExporter.write(
                response,
                "login_audit.csv",
                List.of("id", "user_id", "username", "ip", "user_agent", "result", "message", "created_at"),
                lines);
        // 4. 导出自审计（对齐 gozero 显式写一条 oper-log）
        auditSupport.writeOperLog(
                CurrentUser.userId(),
                CurrentUser.username(),
                "audit",
                "login_export",
                "GET",
                "/api/v1/audit/login/export",
                "",
                0,
                "success",
                "导出登录审计 " + rows.size() + " 条");
    }
}
