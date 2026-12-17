package io.github.jiangbyte.light.system.trigger.http.config;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.config.ISecurityConfigApi;
import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.api.config.param.SecurityConfigPageParam;
import io.github.jiangbyte.light.system.cases.config.service.ISecurityConfigCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 网络安全策略配置接口。
 */
@RestController
@RequestMapping("/api/v1/config/security")
@RequiredArgsConstructor
@AuditLog(module = "配置")
public class SecurityConfigController implements ISecurityConfigApi {

    private final ISecurityConfigCase securityConfigCase;

    /**
     * 配置-安全策略分页。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SECURITY_CONFIG_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "配置：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<ConfigResult>> page(
            SecurityConfigPageParam query, Page<ConfigResult> page) {
        return ApiResponse.ok(securityConfigCase.page(page, query));
    }

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SECURITY_CONFIG_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "配置：修改",
            failSummary = "配置：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateParam req) {
        securityConfigCase.update(req);
        return ApiResponse.ok();
    }
}
