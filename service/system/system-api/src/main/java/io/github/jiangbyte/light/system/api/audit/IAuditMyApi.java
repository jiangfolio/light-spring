package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 我的审计日志 HTTP 契约（登录即可看自己的）。
 */
public interface IAuditMyApi {

    /**
     * 审计-我的登录日志。
     */
    ApiResponse<PageResult<AuditLoginResult>> loginPage(AuditLoginMyPageParam query);

    /**
     * 审计-我的操作日志。
     */
    ApiResponse<PageResult<AuditOperResult>> operPage(AuditOperMyPageParam query);
}
