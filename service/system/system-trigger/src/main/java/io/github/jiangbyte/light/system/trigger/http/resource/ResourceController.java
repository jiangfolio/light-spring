package io.github.jiangbyte.light.system.trigger.http.resource;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.response.ItemsResp;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.resource.IResourceApi;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceCreateReq;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceDetailQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceListQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.api.resource.dto.ResourcePageQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceTreeQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceUpdateReq;
import io.github.jiangbyte.light.system.cases.resource.service.IResourceCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资源管理接口。
 */
@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
public class ResourceController implements IResourceApi {

    private final IResourceCase resourceCase;
    private final ResourceConvert resourceConvert;

    /**
     * 资源-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid ResourceCreateReq req) {
        return ApiResponse.ok(IdResp.of(resourceCase.create(resourceConvert.fromCreate(req))));
    }

    /**
     * 资源-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        resourceCase.delete(resourceConvert.ids(req));
        return ApiResponse.ok();
    }

    /**
     * 资源-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ResourceItem> detail(ResourceDetailQuery query) {
        return ApiResponse.ok(
                resourceConvert.toItem(resourceCase.detail(resourceConvert.detailId(query))));
    }

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_LIST, type = "system")
    @GetMapping("/list")
    public ApiResponse<ItemsResp<ResourceItem>> list(ResourceListQuery query) {
        Long parentId = resourceConvert.parentId(query.getParent_id());
        Integer status = resourceConvert.status(query.getStatus());
        return ApiResponse.ok(
                ItemsResp.of(
                        resourceConvert.toItems(
                                resourceCase.list(
                                        parentId, query.getType(), query.getName(), status))));
    }

    /**
     * 资源-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<ResourceItem>> page(ResourcePageQuery query) {
        var page = resourceConvert.page(query);
        return ApiResponse.ok(
                resourceConvert.toPage(
                        resourceCase.page(
                                page.page(),
                                page.pageSize(),
                                query.getName(),
                                query.getType(),
                                resourceConvert.parentId(query.getParent_id()),
                                resourceConvert.status(query.getStatus()))));
    }

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResp<ResourceNode>> tree(ResourceTreeQuery query) {
        return ApiResponse.ok(
                ItemsResp.of(
                        resourceConvert.toTree(
                                resourceCase.tree(
                                        query.getName(), query.getType(), query.getStatus()))));
    }

    /**
     * 资源-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ResourceUpdateReq req) {
        resourceCase.update(resourceConvert.fromUpdate(req));
        return ApiResponse.ok();
    }
}
