package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.dto.AuditOperExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperPageQuery;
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
    ApiResponse<PageResult<AuditOperItem>> page(AuditOperPageQuery query);

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    void export(AuditOperExportQuery query, HttpServletResponse response) throws IOException;
}
