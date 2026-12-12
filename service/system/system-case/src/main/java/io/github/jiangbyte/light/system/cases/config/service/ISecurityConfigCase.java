package io.github.jiangbyte.light.system.cases.config.service;

import io.github.jiangbyte.light.system.api.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.api.config.dto.ConfigUpdateReq;
import io.github.jiangbyte.light.system.api.config.dto.SecurityConfigPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;

/**
 * 网络安全策略配置用例契约。
 */
public interface ISecurityConfigCase {

    /**
     * 安全配置分页：仅查安全分组。
     */
    PageResult<ConfigItem> page(SecurityConfigPageQuery query);

    /**
     * 安全配置更新：需二次确认；键必须属于安全分组。
     */
    void update(ConfigUpdateReq req);
}
