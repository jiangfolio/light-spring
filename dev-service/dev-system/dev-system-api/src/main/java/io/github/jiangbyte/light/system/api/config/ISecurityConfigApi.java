package io.github.jiangbyte.light.system.api.config;

import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.api.config.param.SecurityConfigPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 网络安全策略配置 HTTP 契约。
 */
public interface ISecurityConfigApi {

    /**
     * 配置-安全策略分页。
     */
    Result<Page<ConfigResult>> page(SecurityConfigPageParam query, Page<ConfigResult> page);

    /**
     * 配置-安全策略更新（需二次确认）。
     */
    Result<Void> update(ConfigUpdateParam req);
}
