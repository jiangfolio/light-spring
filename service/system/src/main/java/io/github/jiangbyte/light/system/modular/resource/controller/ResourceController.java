package io.github.jiangbyte.light.system.modular.resource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.response.ItemsResp;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceCreateReq;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceDetailQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceListQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourcePageQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceTreeQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceUpdateReq;
import io.github.jiangbyte.light.system.modular.resource.service.ResourceService;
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
public class ResourceController {

    private final ResourceService resourceService;

    /**
     * 资源-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid ResourceCreateReq req) {
        return ApiResponse.ok(resourceService.create(req));
    }

    /**
     * 资源-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        resourceService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 资源-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ResourceItem> detail(ResourceDetailQuery query) {
        return ApiResponse.ok(resourceService.detail(query));
    }

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_LIST, type = "system")
    @GetMapping("/list")
    public ApiResponse<ItemsResp<ResourceItem>> list(ResourceListQuery query) {
        return ApiResponse.ok(ItemsResp.of(resourceService.list(query)));
    }

    /**
     * 资源-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<ResourceItem>> page(ResourcePageQuery query) {
        return ApiResponse.ok(resourceService.page(query));
    }

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResp<ResourceNode>> tree(ResourceTreeQuery query) {
        return ApiResponse.ok(ItemsResp.of(resourceService.tree(query)));
    }

    /**
     * 资源-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ResourceUpdateReq req) {
        resourceService.update(req);
        return ApiResponse.ok();
    }
}
