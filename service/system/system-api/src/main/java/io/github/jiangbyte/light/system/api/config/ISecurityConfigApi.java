package io.github.jiangbyte.light.system.api.config;

import io.github.jiangbyte.light.system.api.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.api.config.dto.ConfigUpdateReq;
import io.github.jiangbyte.light.system.api.config.dto.SecurityConfigPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 网络安全策略配置 HTTP 契约。
 */
public interface ISecurityConfigApi {

    /**
     * 配置-安全策略分页。
     */
    ApiResponse<PageResult<ConfigItem>> page(SecurityConfigPageQuery query);

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    ApiResponse<Void> update(ConfigUpdateReq req);
}
