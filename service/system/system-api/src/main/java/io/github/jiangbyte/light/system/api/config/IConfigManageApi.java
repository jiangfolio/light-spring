package io.github.jiangbyte.light.system.api.config;

import io.github.jiangbyte.light.system.api.config.dto.ConfigDetailQuery;
import io.github.jiangbyte.light.system.api.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.api.config.dto.ConfigPageQuery;
import io.github.jiangbyte.light.system.api.config.dto.ConfigPublicResp;
import io.github.jiangbyte.light.system.api.config.dto.ConfigUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 系统配置管理 HTTP 契约：通用配置页与公开白名单。
 */
public interface IConfigManageApi {

    /**
     * 配置-详情。
     */
    ApiResponse<ConfigItem> detail(ConfigDetailQuery query);

    /**
     * 配置-分页列表。
     */
    ApiResponse<PageResult<ConfigItem>> page(ConfigPageQuery query);

    /**
     * 配置-公开访问（公开端点，硬编码白名单）。
     */
    ApiResponse<ConfigPublicResp> publicConfigs();

    /**
     * 配置-更新（敏感键需二次确认）。
     */
    ApiResponse<Void> update(ConfigUpdateReq req);
}
