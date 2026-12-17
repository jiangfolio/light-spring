package io.github.jiangbyte.light.system.api.config;

import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.api.config.param.SecurityConfigPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 网络安全策略配置 HTTP 契约。
 */
public interface ISecurityConfigApi {

    /**
     * 配置-安全策略分页。
     */
    ApiResponse<Page<ConfigResult>> page(SecurityConfigPageParam query, Page<ConfigResult> page);

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    ApiResponse<Void> update(ConfigUpdateParam req);
}
