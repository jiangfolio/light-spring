package io.github.jiangbyte.light.system.trigger.http.audit;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.util.TimeUtil;
import io.github.jiangbyte.light.infrastructure.web.csv.CsvExporter;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.infrastructure.support.AuditSupport;
import io.github.jiangbyte.light.system.infrastructure.support.ReauthSupport;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.system.api.audit.IAuditOperApi;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperPageParam;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditOperCase;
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
public class AuditOperController implements IAuditOperApi {

    private final IAuditOperCase auditOperCase;
    private final CsvExporter csvExporter;
    private final ReauthSupport reauthSupport;
    private final AuditSupport auditSupport;

    /**
     * 审计-操作日志分页。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_OPER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<AuditOperResult>> page(
            AuditOperPageParam query, Page<AuditOperResult> page) {
        return ApiResponse.ok(auditOperCase.page(page, query));
    }

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_AUDIT_OPER_EXPORT, type = "system")
    @GetMapping("/export")
    public void export(AuditOperExportParam query, HttpServletResponse response) throws IOException {
        // 1. 二次确认票据（一次性）
        reauthSupport.require(CurrentUser.userId());
        // 2. 拉取有界导出行
        List<OperLogEntity> rows = auditOperCase.exportRows(query);
        // 3. 组装 CSV（含结果名映射）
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
