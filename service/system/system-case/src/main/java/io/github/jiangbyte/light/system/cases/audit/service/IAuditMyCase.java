package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 我的审计日志用例契约：登录日志与操作日志。
 */
public interface IAuditMyCase {

    /**
     * 我的登录日志分页。
     */
    Page<AuditLoginResult> loginPage(Page<?> page, AuditLoginMyPageParam query);

    /**
     * 我的操作日志分页。
     */
    Page<AuditOperResult> operPage(Page<?> page, AuditOperMyPageParam query);
}
