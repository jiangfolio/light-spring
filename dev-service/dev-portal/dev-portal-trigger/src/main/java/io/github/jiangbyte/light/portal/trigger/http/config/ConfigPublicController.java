package io.github.jiangbyte.light.portal.trigger.http.config;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.api.config.IConfigPublicApi;
import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicItemResult;
import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.portal.cases.config.service.IConfigPublicCase;
import io.github.jiangbyte.light.shared.core.response.Result;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 配置接口（只读）。
 */
@Tag(name = "配置接口（只读）")
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
@AuditLog(module = "配置")
public class ConfigPublicController implements IConfigPublicApi {

    private final IConfigPublicCase configPublicCase;

    /**
     * GET /api/v1/config/public：公开配置（无需登录）。
     */
    @Override
    @SaIgnore
    @AuditLog(
            module = "配置",
            name = "publicConfigs",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "配置：publicConfigs",
            failSummary = "配置：publicConfigs失败：#{#safeError}")
    @Operation(summary = "公开配置（无需登录）")
    @GetMapping("/public")
    public Result<ConfigPublicResult> publicConfigs() {
        List<ConfigPublicItemResult> items =
                configPublicCase.listPublic().stream()
                        .map(row -> BeanUtil.toBean(row, ConfigPublicItemResult.class))
                        .toList();
        ConfigPublicResult resp = new ConfigPublicResult();
        resp.setItems(items);
        return Result.success(resp);
    }
}
