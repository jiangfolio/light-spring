package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 登录审计 HTTP 契约：分页 + CSV 导出。
 */
public interface IAuditLoginApi {

    /**
     * 审计-登录日志分页。
     */
    ApiResponse<PageResult<AuditLoginItem>> page(AuditLoginPageQuery query);

    /**
     * 审计-登录日志导出（CSV 流，需二次确认票据）。
     */
    void export(AuditLoginExportQuery query, HttpServletResponse response) throws IOException;
}
