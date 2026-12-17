package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.types.page.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 我的审计日志：委托登录/操作审计用例查询当前登录人的记录。
 */
@Service
@RequiredArgsConstructor
public class AuditMyCase implements IAuditMyCase {

    private final IAuditLoginCase auditLoginCase;
    private final IAuditOperCase auditOperCase;

    /**
     * 我的登录日志分页。
     */
    @Override
    public PageResult<AuditLoginResult> loginPage(AuditLoginMyPageParam query) {
        return auditLoginCase.myPage(query);
    }

    /**
     * 我的操作日志分页。
     */
    @Override
    public PageResult<AuditOperResult> operPage(AuditOperMyPageParam query) {
        return auditOperCase.myPage(query);
    }
}
