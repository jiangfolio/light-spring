package io.github.jiangbyte.light.system.modular.config.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.config.result.ConfigResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.modular.config.param.SecurityConfigPageParam;
import io.github.jiangbyte.light.system.modular.config.service.SecurityConfigService;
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
public class SecurityConfigController {

    private final SecurityConfigService securityConfigService;

    /**
     * 配置-安全策略分页。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SECURITY_CONFIG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<ConfigResult>> page(SecurityConfigPageParam query, Page<ConfigResult> page) {
        return ApiResponse.ok(securityConfigService.page(page, query));
    }

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SECURITY_CONFIG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateParam req) {
        securityConfigService.update(req);
        return ApiResponse.ok();
    }
}
