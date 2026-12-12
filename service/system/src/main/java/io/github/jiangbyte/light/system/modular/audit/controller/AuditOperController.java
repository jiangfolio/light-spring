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
import io.github.jiangbyte.light.system.modular.audit.convert.AuditOperConvert;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditOperExportQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditOperPageQuery;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.system.modular.audit.service.AuditOperService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作审计接口：分页 + CSV 导出（导出需二次确认，不走 JSON 包络）。
 */
@RestController
@RequestMapping("/api/v1/audit/oper")
@RequiredArgsConstructor
public class AuditOperController {

    private final AuditOperService auditOperService;
    private final AuditOperConvert auditOperConvert;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;
    private final AuditSupport auditSupport;

    /**
     * 审计-操作日志分页。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_OPER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<AuditOperItem>> page(AuditOperPageQuery query) {
        return ApiResponse.ok(auditOperService.page(query));
    }

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_OPER_EXPORT, type = "system")
    @GetMapping("/export")
    public void export(AuditOperExportQuery query, HttpServletResponse response) throws IOException {
        // 1. 二次确认票据（一次性）
        reauthSupport.require(CurrentUser.userId());
        // 2. 拉取有界导出行
        List<SysOperLog> rows = auditOperService.exportRows(query);
        // 3. 组装 CSV（含结果名映射）
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (SysOperLog row : rows) {
            AuditOperItem item = auditOperConvert.toItem(row);
            lines.add(
                    List.of(
                            item.getId(),
                            item.getUserId(),
                            item.getUsername(),
                            item.getModule(),
                            item.getAction(),
                            item.getMethod(),
                            item.getPath(),
                            item.getReqBody(),
                            item.getIp(),
                            item.getLatencyMs(),
                            item.getResult(),
                            item.getMessage(),
                            TimeUtil.format(item.getCreatedAt())));
        }
        csvExporter.write(
                response,
                "oper_audit.csv",
                List.of(
                        "id",
                        "user_id",
                        "username",
                        "module",
                        "action",
                        "method",
                        "path",
                        "req_body",
                        "ip",
                        "latency_ms",
                        "result",
                        "message",
                        "created_at"),
                lines);
        // 导出自审计（对齐 gozero 显式写一条 oper-log）
        auditSupport.writeOperLog(
                CurrentUser.userId(),
                CurrentUser.username(),
                "audit",
                "oper_export",
                "GET",
                "/api/v1/audit/oper/export",
                "",
                0,
                "success",
                "导出操作审计 " + rows.size() + " 条");
    }
}
