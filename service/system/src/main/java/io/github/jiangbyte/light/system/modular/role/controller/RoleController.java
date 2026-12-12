package io.github.jiangbyte.light.system.modular.role.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.modular.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.modular.role.dto.RoleItem;
import io.github.jiangbyte.light.system.modular.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.modular.role.dto.RoleUpdateReq;
import io.github.jiangbyte.light.system.modular.role.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色管理接口。
 */
@RestController
@RequestMapping("/api/v1/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
     * 角色-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid RoleCreateReq req) {
        return ApiResponse.ok(roleService.create(req));
    }

    /**
     * 角色-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        roleService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<RoleItem> detail(RoleDetailQuery query) {
        return ApiResponse.ok(roleService.detail(query));
    }

    /**
     * 角色-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<RoleItem>> page(RolePageQuery query) {
        return ApiResponse.ok(roleService.page(query));
    }

    /**
     * 角色-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid RoleUpdateReq req) {
        roleService.update(req);
        return ApiResponse.ok();
    }
}
