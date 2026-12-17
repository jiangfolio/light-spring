package io.github.jiangbyte.light.system.modular.resource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.common.response.ItemsResult;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceDetailParam;
import io.github.jiangbyte.light.system.modular.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.modular.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.modular.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceUpdateParam;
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
    public ApiResponse<Void> create(@RequestBody @Valid ResourceCreateParam req) {
        resourceService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 资源-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        resourceService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 资源-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ResourceResult> detail(ResourceDetailParam query) {
        return ApiResponse.ok(resourceService.detail(query));
    }

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_LIST, type = "system")
    @GetMapping("/list")
    public ApiResponse<ItemsResult<ResourceResult>> list(ResourceListParam query) {
        return ApiResponse.ok(ItemsResult.of(resourceService.list(query)));
    }

    /**
     * 资源-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<ResourceResult>> page(ResourcePageParam query, Page<ResourceResult> page) {
        return ApiResponse.ok(resourceService.page(page, query));
    }

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResult<ResourceNodeResult>> tree(ResourceTreeParam query) {
        return ApiResponse.ok(ItemsResult.of(resourceService.tree(query)));
    }

    /**
     * 资源-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ResourceUpdateParam req) {
        resourceService.update(req);
        return ApiResponse.ok();
    }
}
