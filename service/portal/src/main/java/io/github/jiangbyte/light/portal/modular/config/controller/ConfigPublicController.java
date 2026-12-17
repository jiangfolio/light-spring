package io.github.jiangbyte.light.portal.modular.config.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.portal.modular.config.service.ConfigPublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配置接口。
 */
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class ConfigPublicController {

    private final ConfigPublicService configPublicService;

    /**
     * GET /api/v1/config/public：公开配置（无需登录）。
     */
    @SaIgnore
    @GetMapping("/public")
    public ApiResponse<ConfigPublicResult> publicConfigs() {
        return ApiResponse.ok(configPublicService.listPublic());
    }
}
