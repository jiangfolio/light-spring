package io.github.jiangbyte.light.system.api.resource;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.system.api.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.api.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.shared.core.response.ItemsResult;

/**
 * 资源管理 HTTP 契约。
 */
public interface IResourceApi {

    /**
     * 资源-创建。
     */
    Result<Void> create(ResourceCreateParam req);

    /**
     * 资源-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 资源-详情。
     */
    Result<ResourceResult> detail(IdParam query);

    /**
     * 资源-列表。
     */
    Result<ItemsResult<ResourceResult>> list(ResourceListParam query);

    /**
     * 资源-分页列表。
     */
    Result<Page<ResourceResult>> page(ResourcePageParam query, Page<ResourceResult> page);

    /**
     * 资源-树形列表。
     */
    Result<ItemsResult<ResourceNodeResult>> tree(ResourceTreeParam query);

    /**
     * 资源-更新。
     */
    Result<Void> update(ResourceUpdateParam req);
}
