package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 操作审计 HTTP 契约：分页 + CSV 导出。
 */
public interface IAuditOperApi {

    /**
     * 审计-操作日志分页。
     */
    Result<Page<AuditOperResult>> page(AuditOperPageParam query, Page<AuditOperResult> page);

    /**
     * 审计-操作日志导出（CSV 流，需二次确认票据）。
     */
    void export(
            String username,
            String module,
            String result,
            String createdFrom,
            String createdTo,
            HttpServletResponse response)
            throws IOException;
}
