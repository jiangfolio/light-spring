package io.github.jiangbyte.light.system.trigger.http.config;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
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
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 网络安全策略配置接口。
 */
@Tag(name = "网络安全策略配置接口")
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
    @SaCheckPermission(value = "system:security_config:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "配置：分页查询失败：#{#safeError}")
    @Operation(summary = "配置-安全策略分页")
    @GetMapping("/page")
    public Result<Page<ConfigResult>> page(
            SecurityConfigPageParam query, Page<ConfigResult> page) {
        return Result.success(securityConfigCase.page(page, query));
    }

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = "system:security_config:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "配置：修改",
            failSummary = "配置：修改失败：#{#safeError}")
    @Operation(summary = "配置-安全策略更新（需二次确认）")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid ConfigUpdateParam req) {
        securityConfigCase.update(req);
        return Result.success();
    }
}
