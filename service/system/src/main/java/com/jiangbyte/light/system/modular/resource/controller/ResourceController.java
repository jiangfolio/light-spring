package com.jiangbyte.light.system.modular.resource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.perm.Perm;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceCreateReq;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceDetailQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceItem;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceListQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceNode;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourcePageQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceTreeQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceUpdateReq;
import com.jiangbyte.light.system.modular.resource.service.ResourceService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 资源管理接口。 */
@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
public class ResourceController {

  private final ResourceService resourceService;

  /** 资源-创建。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid ResourceCreateReq req) {
    return ApiResponse.ok(resourceService.create(req));
  }

  /** 资源-删除。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    resourceService.delete(req);
    return ApiResponse.ok();
  }

  /** 资源-详情。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<ResourceItem> detail(ResourceDetailQuery query) {
    return ApiResponse.ok(resourceService.detail(query));
  }

  /** 资源-列表。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_LIST)
  @GetMapping("/list")
  public ApiResponse<List<ResourceItem>> list(ResourceListQuery query) {
    return ApiResponse.ok(resourceService.list(query));
  }

  /** 资源-分页列表。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<ResourceItem>> page(ResourcePageQuery query) {
    return ApiResponse.ok(resourceService.page(query));
  }

  /** 资源-树形列表。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_TREE)
  @GetMapping("/tree")
  public ApiResponse<List<ResourceNode>> tree(ResourceTreeQuery query) {
    return ApiResponse.ok(resourceService.tree(query));
  }

  /** 资源-更新。 */
  @SaCheckPermission(Perm.SYSTEM_RESOURCE_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid ResourceUpdateReq req) {
    resourceService.update(req);
    return ApiResponse.ok();
  }
}
