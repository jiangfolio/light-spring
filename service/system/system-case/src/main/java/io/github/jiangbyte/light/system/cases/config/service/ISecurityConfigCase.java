package io.github.jiangbyte.light.system.cases.config.service;

import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.api.config.param.SecurityConfigPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 网络安全策略配置用例契约。
 */
public interface ISecurityConfigCase {

    /**
     * 安全配置分页：仅查安全分组。
     */
    Page<ConfigResult> page(Page<?> page, SecurityConfigPageParam query);

    /**
     * 安全配置更新：需二次确认；键必须属于安全分组。
     */
    void update(ConfigUpdateParam req);
}
