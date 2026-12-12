package io.github.jiangbyte.light.system.trigger.http.role;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.role.IRoleApi;
import io.github.jiangbyte.light.system.api.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.api.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleItem;
import io.github.jiangbyte.light.system.api.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleUpdateReq;
import io.github.jiangbyte.light.system.cases.role.service.IRoleCase;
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
public class RoleController implements IRoleApi {

    private final IRoleCase roleCase;

    /**
     * 角色-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid RoleCreateReq req) {
        return ApiResponse.ok(roleCase.create(req));
    }

    /**
     * 角色-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        roleCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<RoleItem> detail(RoleDetailQuery query) {
        return ApiResponse.ok(roleCase.detail(query));
    }

    /**
     * 角色-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<RoleItem>> page(RolePageQuery query) {
        return ApiResponse.ok(roleCase.page(query));
    }

    /**
     * 角色-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid RoleUpdateReq req) {
        roleCase.update(req);
        return ApiResponse.ok();
    }
}
