package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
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
    public PageResult<AuditLoginItem> loginPage(AuditLoginMyPageQuery query) {
        return auditLoginCase.myPage(query);
    }

    /**
     * 我的操作日志分页。
     */
    @Override
    public PageResult<AuditOperItem> operPage(AuditOperMyPageQuery query) {
        return auditOperCase.myPage(query);
    }
}
