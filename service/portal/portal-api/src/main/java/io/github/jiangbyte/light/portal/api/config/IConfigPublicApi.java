package io.github.jiangbyte.light.portal.api.config;

import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户公开配置 HTTP 契约（只读）。
 */
public interface IConfigPublicApi {

    /**
     * 公开配置（无需登录）。
     */
    ApiResponse<ConfigPublicResult> publicConfigs();
}
