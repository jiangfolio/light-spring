package io.github.jiangbyte.light.system.modular.config.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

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
@AuditLog(module = "配置")
public class ConfigManageController {

    private final ConfigManageService configManageService;

    /**
     * 配置-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：查询详情",
            failSummary = "配置：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<ConfigResult> detail(ConfigDetailParam query) {
        return ApiResponse.ok(configManageService.detail(query));
    }

    /**
     * 配置-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "配置：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<ConfigResult>> page(ConfigPageParam query, Page<ConfigResult> page) {
        return ApiResponse.ok(configManageService.page(page, query));
    }

    /**
     * 配置-公开访问（公开端点，硬编码白名单）。
     */
    @AuditLog(
            module = "配置",
            name = "publicConfigs",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：publicConfigs",
            failSummary = "配置：publicConfigs失败：#{#safeError}")
    @GetMapping("/public")
    public ApiResponse<ConfigPublicResult> publicConfigs() {
        return ApiResponse.ok(configManageService.publicConfigs());
    }

    /**
     * 配置-更新（敏感键需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "配置",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "配置：修改",
            failSummary = "配置：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateParam req) {
        configManageService.update(req);
        return ApiResponse.ok();
    }
}
