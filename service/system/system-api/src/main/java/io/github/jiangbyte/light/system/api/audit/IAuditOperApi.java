package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperPageParam;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 操作审计 HTTP 契约：分页 + CSV 导出。
 */
public interface IAuditOperApi {

    /**
     * 审计-操作日志分页。
     */
    ApiResponse<PageResult<AuditOperResult>> page(AuditOperPageParam query);

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    void export(AuditOperExportParam query, HttpServletResponse response) throws IOException;
}
