package io.github.jiangbyte.light.system.api.audit;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 我的审计日志 HTTP 契约（登录即可看自己的）。
 */
public interface IAuditMyApi {

    /**
     * 审计-我的登录日志。
     */
    ApiResponse<PageResult<AuditLoginItem>> loginPage(AuditLoginMyPageQuery query);

    /**
     * 审计-我的操作日志。
     */
    ApiResponse<PageResult<AuditOperItem>> operPage(AuditOperMyPageQuery query);
}
