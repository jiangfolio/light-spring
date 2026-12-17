package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.types.page.PageResult;

/**
 * 我的审计日志用例契约：登录日志与操作日志。
 */
public interface IAuditMyCase {

    /**
     * 我的登录日志分页。
     */
    PageResult<AuditLoginResult> loginPage(AuditLoginMyPageParam query);

    /**
     * 我的操作日志分页。
     */
    PageResult<AuditOperResult> operPage(AuditOperMyPageParam query);
}
