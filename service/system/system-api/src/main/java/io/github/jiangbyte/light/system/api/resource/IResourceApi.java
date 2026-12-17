package io.github.jiangbyte.light.system.api.resource;

import io.github.jiangbyte.light.system.api.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceDetailParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.api.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.types.response.ItemsResult;

/**
 * 资源管理 HTTP 契约。
 */
public interface IResourceApi {

    /**
     * 资源-创建。
     */
    ApiResponse<Void> create(ResourceCreateParam req);

    /**
     * 资源-删除。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 资源-详情。
     */
    ApiResponse<ResourceResult> detail(ResourceDetailParam query);

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    ApiResponse<ItemsResult<ResourceResult>> list(ResourceListParam query);

    /**
     * 资源-分页列表。
     */
    ApiResponse<Page<ResourceResult>> page(ResourcePageParam query, Page<ResourceResult> page);

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    ApiResponse<ItemsResult<ResourceNodeResult>> tree(ResourceTreeParam query);

    /**
     * 资源-更新。
     */
    ApiResponse<Void> update(ResourceUpdateParam req);
}
