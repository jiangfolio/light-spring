package io.github.jiangbyte.light.system.trigger.http.config;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.config.IConfigManageApi;
import io.github.jiangbyte.light.system.api.config.dto.ConfigDetailQuery;
import io.github.jiangbyte.light.system.api.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.api.config.dto.ConfigPageQuery;
import io.github.jiangbyte.light.system.api.config.dto.ConfigPublicResp;
import io.github.jiangbyte.light.system.api.config.dto.ConfigUpdateReq;
import io.github.jiangbyte.light.system.cases.config.service.IConfigManageCase;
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
public class ConfigManageController implements IConfigManageApi {

    private final IConfigManageCase configManageCase;

    /**
     * 配置-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ConfigItem> detail(ConfigDetailQuery query) {
        return ApiResponse.ok(configManageCase.detail(query));
    }

    /**
     * 配置-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<ConfigItem>> page(ConfigPageQuery query) {
        return ApiResponse.ok(configManageCase.page(query));
    }

    /**
     * 配置-公开访问（公开端点，硬编码白名单）。
     */
    @Override
    @GetMapping("/public")
    public ApiResponse<ConfigPublicResp> publicConfigs() {
        return ApiResponse.ok(configManageCase.publicConfigs());
    }

    /**
     * 配置-更新（敏感键需二次确认）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_CONFIG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateReq req) {
        configManageCase.update(req);
        return ApiResponse.ok();
    }
}
