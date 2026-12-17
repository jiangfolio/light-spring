package io.github.jiangbyte.light.system.api.config;

import io.github.jiangbyte.light.system.api.config.param.ConfigDetailParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigPageParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 系统配置管理 HTTP 契约：通用配置页与公开白名单。
 */
public interface IConfigManageApi {

    /**
     * 配置-详情。
     */
    ApiResponse<ConfigResult> detail(ConfigDetailParam query);

    /**
     * 配置-分页列表。
     */
    ApiResponse<Page<ConfigResult>> page(ConfigPageParam query, Page<ConfigResult> page);

    /**
     * 配置-公开访问（公开端点，硬编码白名单）。
     */
    ApiResponse<ConfigPublicResult> publicConfigs();

    /**
     * 配置-更新（敏感键需二次确认）。
     */
    ApiResponse<Void> update(ConfigUpdateParam req);
}
