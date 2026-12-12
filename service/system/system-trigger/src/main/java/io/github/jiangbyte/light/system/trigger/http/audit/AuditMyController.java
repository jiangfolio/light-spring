package io.github.jiangbyte.light.system.trigger.http.audit;

import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.audit.IAuditMyApi;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
import io.github.jiangbyte.light.system.cases.audit.service.IAuditMyCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的审计日志接口（登录即可看自己的）。
 */
@RestController
@RequestMapping("/api/v1/audit/my")
@RequiredArgsConstructor
public class AuditMyController implements IAuditMyApi {

    private final IAuditMyCase auditMyCase;

    /**
     * 审计-我的登录日志。
     */
    @Override
    @GetMapping("/login/page")
    public ApiResponse<PageResult<AuditLoginItem>> loginPage(AuditLoginMyPageQuery query) {
        return ApiResponse.ok(auditMyCase.loginPage(query));
    }

    /**
     * 审计-我的操作日志。
     */
    @Override
    @GetMapping("/oper/page")
    public ApiResponse<PageResult<AuditOperItem>> operPage(AuditOperMyPageQuery query) {
        return ApiResponse.ok(auditMyCase.operPage(query));
    }
}
