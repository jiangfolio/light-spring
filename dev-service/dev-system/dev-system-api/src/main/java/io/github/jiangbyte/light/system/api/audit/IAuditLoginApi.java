package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 登录审计 HTTP 契约：分页 + CSV 导出。
 */
public interface IAuditLoginApi {

    /**
     * 审计-登录日志分页。
     */
    Result<Page<AuditLoginResult>> page(AuditLoginPageParam query, Page<AuditLoginResult> page);

    /**
     * 审计-登录日志导出（CSV 流，需二次确认票据）。
     */
    void export(
            String username,
            String result,
            String createdFrom,
            String createdTo,
            HttpServletResponse response)
            throws IOException;
}
