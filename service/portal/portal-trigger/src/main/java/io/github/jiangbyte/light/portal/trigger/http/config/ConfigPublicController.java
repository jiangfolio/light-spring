package io.github.jiangbyte.light.portal.trigger.http.config;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.api.config.IConfigPublicApi;
import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicItemResult;
import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.portal.cases.config.service.IConfigPublicCase;
import io.github.jiangbyte.light.types.response.ApiResponse;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配置接口（只读）。
 */
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class ConfigPublicController implements IConfigPublicApi {

    private final IConfigPublicCase configPublicCase;

    /**
     * GET /api/v1/config/public：公开配置（无需登录）。
     */
    @Override
    @SaIgnore
    @GetMapping("/public")
    public ApiResponse<ConfigPublicResult> publicConfigs() {
        List<ConfigPublicItemResult> items =
                configPublicCase.listPublic().stream()
                        .map(row -> BeanUtil.toBean(row, ConfigPublicItemResult.class))
                        .toList();
        ConfigPublicResult resp = new ConfigPublicResult();
        resp.setItems(items);
        return ApiResponse.ok(resp);
    }
}
