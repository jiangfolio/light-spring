package io.github.jiangbyte.light.system.modular.audit.service;

import cn.hutool.core.bean.BeanUtil;

import io.github.jiangbyte.light.common.core.audit.AuditLog;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.util.TimeUtil;
import io.github.jiangbyte.light.common.web.CsvExporter;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.modular.audit.result.AuditOperResult;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 流式审计导出的业务入口；真实行数作为注解摘要的返回值。 */
@Component
@RequiredArgsConstructor
public class AuditExportHandler {

    private final AuditLoginService auditLoginService;
    private final AuditOperService auditOperService;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;

    @AuditLog(
            module = "审计",
            name = "login_export",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "导出登录审计 #{#result} 条",
            failSummary = "导出登录审计失败：#{#safeError}")
    public int login(
            AuditLoginExportParam query, HttpServletResponse response) throws IOException {
        reauthSupport.require(CurrentUser.userId());
        List<SysLoginLog> rows = auditLoginService.exportRows(query);
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (SysLoginLog row : rows) {
            AuditLoginResult item = BeanUtil.toBean(row, AuditLoginResult.class);
            lines.add(
                    List.of(
                            String.valueOf(item.getId()),
                            String.valueOf(item.getUserId()),
                            item.getUsername(),
                            item.getIp(),
                            item.getUserAgent(),
                            String.valueOf(item.getResult()),
                            item.getMessage(),
                            TimeUtil.format(item.getCreatedAt())));
        }
        csvExporter.write(
                response,
                "login_audit.csv",
                List.of("id", "user_id", "username", "ip", "user_agent", "result", "message", "created_at"),
                lines);
        return rows.size();
    }

    @AuditLog(
            module = "审计",
            name = "oper_export",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "导出操作审计 #{#result} 条",
            failSummary = "导出操作审计失败：#{#safeError}")
    public int oper(
            AuditOperExportParam query, HttpServletResponse response) throws IOException {
        reauthSupport.require(CurrentUser.userId());
        List<SysOperLog> rows = auditOperService.exportRows(query);
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (SysOperLog row : rows) {
            AuditOperResult item = BeanUtil.toBean(row, AuditOperResult.class);
            lines.add(
                    List.of(
                            String.valueOf(item.getId()),
                            String.valueOf(item.getUserId()),
                            item.getUsername(),
                            item.getModule(),
                            item.getAction(),
                            item.getMethod(),
                            item.getPath(),
                            item.getReqBody(),
                            item.getIp(),
                            String.valueOf(item.getLatencyMs()),
                            String.valueOf(item.getResult()),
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
        return rows.size();
    }
}
