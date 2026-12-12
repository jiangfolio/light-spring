package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;

/**
 * 我的审计日志用例契约：登录日志与操作日志。
 */
public interface IAuditMyCase {

    /**
     * 我的登录日志分页。
     */
    PageResult<AuditLoginItem> loginPage(AuditLoginMyPageQuery query);

    /**
     * 我的操作日志分页。
     */
    PageResult<AuditOperItem> operPage(AuditOperMyPageQuery query);
}
