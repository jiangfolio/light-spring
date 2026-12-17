package io.github.jiangbyte.light.system.modular.audit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.system.modular.audit.service.AuditLoginService;
import io.github.jiangbyte.light.system.modular.audit.service.AuditOperService;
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
public class AuditMyController {

    private final AuditLoginService auditLoginService;
    private final AuditOperService auditOperService;

    /**
     * 审计-我的登录日志。
     */
    @GetMapping("/login/page")
    public ApiResponse<Page<AuditLoginResult>> loginPage(AuditLoginMyPageParam query, Page<AuditLoginResult> page) {
        return ApiResponse.ok(auditLoginService.myPage(page, query));
    }

    /**
     * 审计-我的操作日志。
     */
    @GetMapping("/oper/page")
    public ApiResponse<Page<AuditOperResult>> operPage(AuditOperMyPageParam query, Page<AuditOperResult> page) {
        return ApiResponse.ok(auditOperService.myPage(page, query));
    }
}
