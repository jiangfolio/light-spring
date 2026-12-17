package io.github.jiangbyte.light.system.trigger.http.audit;

import cn.hutool.core.bean.BeanUtil;

import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;
import io.github.jiangbyte.light.infrastructure.web.csv.CsvExporter;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditLoginCase;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditOperCase;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.system.infrastructure.support.ReauthSupport;
import io.github.jiangbyte.light.types.util.TimeUtil;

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

    private final IAuditLoginCase auditLoginCase;
    private final IAuditOperCase auditOperCase;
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
        List<LoginLogEntity> rows = auditLoginCase.exportRows(query);
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (LoginLogEntity row : rows) {
            AuditLoginResult item = BeanUtil.toBean(row, AuditLoginResult.class);
            item.setResultName(AuditResultNames.name(row.getResult()));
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
        List<OperLogEntity> rows = auditOperCase.exportRows(query);
        List<List<String>> lines = new ArrayList<>(rows.size());
        for (OperLogEntity row : rows) {
            AuditOperResult item = BeanUtil.toBean(row, AuditOperResult.class);
            item.setResultName(AuditResultNames.name(row.getResult()));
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
