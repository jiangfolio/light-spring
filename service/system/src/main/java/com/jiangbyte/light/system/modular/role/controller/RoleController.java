package com.jiangbyte.light.system.modular.role.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.perm.Perm;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleCreateReq;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleDetailQuery;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleItem;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RolePageQuery;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleUpdateReq;
import com.jiangbyte.light.system.modular.role.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 角色管理接口。 */
@RestController
@RequestMapping("/api/v1/role")
@RequiredArgsConstructor
public class RoleController {

  private final RoleService roleService;

  /** 角色-创建。 */
  @SaCheckPermission(Perm.SYSTEM_ROLE_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid RoleCreateReq req) {
    return ApiResponse.ok(roleService.create(req));
  }

  /** 角色-删除。 */
  @SaCheckPermission(Perm.SYSTEM_ROLE_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    roleService.delete(req);
    return ApiResponse.ok();
  }

  /** 角色-详情。 */
  @SaCheckPermission(Perm.SYSTEM_ROLE_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<RoleItem> detail(RoleDetailQuery query) {
    return ApiResponse.ok(roleService.detail(query));
  }

  /** 角色-分页列表。 */
  @SaCheckPermission(Perm.SYSTEM_ROLE_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<RoleItem>> page(RolePageQuery query) {
    return ApiResponse.ok(roleService.page(query));
  }

  /** 角色-更新。 */
  @SaCheckPermission(Perm.SYSTEM_ROLE_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid RoleUpdateReq req) {
    roleService.update(req);
    return ApiResponse.ok();
  }
}
