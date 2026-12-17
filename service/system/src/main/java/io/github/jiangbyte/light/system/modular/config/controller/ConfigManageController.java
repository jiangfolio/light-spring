package io.github.jiangbyte.light.system.modular.config.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.config.param.ConfigDetailParam;
import io.github.jiangbyte.light.system.modular.config.result.ConfigResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigPageParam;
import io.github.jiangbyte.light.system.modular.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.modular.config.service.ConfigManageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统配置接口：通用配置页与公开白名单（公开）。
 */
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class ConfigManageController {

    private final ConfigManageService configManageService;

    /**
     * 配置-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ConfigResult> detail(ConfigDetailParam query) {
        return ApiResponse.ok(configManageService.detail(query));
    }

    /**
     * 配置-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<ConfigResult>> page(ConfigPageParam query, Page<ConfigResult> page) {
        return ApiResponse.ok(configManageService.page(page, query));
    }

    /**
     * 配置-公开访问（公开端点，硬编码白名单）。
     */
    @GetMapping("/public")
    public ApiResponse<ConfigPublicResult> publicConfigs() {
        return ApiResponse.ok(configManageService.publicConfigs());
    }

    /**
     * 配置-更新（敏感键需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateParam req) {
        configManageService.update(req);
        return ApiResponse.ok();
    }
}
