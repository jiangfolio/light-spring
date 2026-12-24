package io.github.jiangbyte.light.portal.api.config;

import io.github.jiangbyte.light.portal.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 门户公开配置 HTTP 契约（只读）。
 */
public interface IConfigPublicApi {

    /**
     * 公开配置（无需登录）。
     */
    Result<ConfigPublicResult> publicConfigs();
}
