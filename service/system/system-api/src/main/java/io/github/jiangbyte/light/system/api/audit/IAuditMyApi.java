package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 我的审计日志 HTTP 契约（登录即可看自己的）。
 */
public interface IAuditMyApi {

    /**
     * 审计-我的登录日志。
     */
    ApiResponse<Page<AuditLoginResult>> loginPage(AuditLoginMyPageParam query, Page<AuditLoginResult> page);

    /**
     * 审计-我的操作日志。
     */
    ApiResponse<Page<AuditOperResult>> operPage(AuditOperMyPageParam query, Page<AuditOperResult> page);
}
