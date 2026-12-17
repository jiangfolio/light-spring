package io.github.jiangbyte.light.system.trigger.http.role;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.role.IRoleApi;
import io.github.jiangbyte.light.system.api.role.param.RoleCreateParam;
import io.github.jiangbyte.light.system.api.role.param.RoleDetailParam;
import io.github.jiangbyte.light.system.api.role.result.RoleResult;
import io.github.jiangbyte.light.system.api.role.param.RolePageParam;
import io.github.jiangbyte.light.system.api.role.param.RoleUpdateParam;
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
    public ApiResponse<Void> create(@RequestBody @Valid RoleCreateParam req) {
        roleCase.create(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        roleCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<RoleResult> detail(RoleDetailParam query) {
        return ApiResponse.ok(roleCase.detail(query));
    }

    /**
     * 角色-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<RoleResult>> page(RolePageParam query, Page<RoleResult> page) {
        return ApiResponse.ok(roleCase.page(page, query));
    }

    /**
     * 角色-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid RoleUpdateParam req) {
        roleCase.update(req);
        return ApiResponse.ok();
    }
}
