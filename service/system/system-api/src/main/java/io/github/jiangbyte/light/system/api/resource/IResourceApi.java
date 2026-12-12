package io.github.jiangbyte.light.system.api.resource;

import io.github.jiangbyte.light.system.api.resource.dto.ResourceCreateReq;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceDetailQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceListQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.api.resource.dto.ResourcePageQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceTreeQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.response.ItemsResp;

/**
 * 资源管理 HTTP 契约。
 */
public interface IResourceApi {

    /**
     * 资源-创建。
     */
    ApiResponse<IdResp> create(ResourceCreateReq req);

    /**
     * 资源-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 资源-详情。
     */
    ApiResponse<ResourceItem> detail(ResourceDetailQuery query);

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    ApiResponse<ItemsResp<ResourceItem>> list(ResourceListQuery query);

    /**
     * 资源-分页列表。
     */
    ApiResponse<PageResult<ResourceItem>> page(ResourcePageQuery query);

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    ApiResponse<ItemsResp<ResourceNode>> tree(ResourceTreeQuery query);

    /**
     * 资源-更新。
     */
    ApiResponse<Void> update(ResourceUpdateReq req);
}
