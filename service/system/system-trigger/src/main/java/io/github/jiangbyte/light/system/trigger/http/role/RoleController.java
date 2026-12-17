package io.github.jiangbyte.light.system.trigger.http.role;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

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
@AuditLog(module = "角色")
public class RoleController implements IRoleApi {

    private final IRoleCase roleCase;

    /**
     * 角色-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：创建",
            failSummary = "角色：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid RoleCreateParam req) {
        roleCase.create(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "角色：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        roleCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "角色：查询详情",
            failSummary = "角色：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<RoleResult> detail(RoleDetailParam query) {
        return ApiResponse.ok(roleCase.detail(query));
    }

    /**
     * 角色-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "角色：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "角色：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<RoleResult>> page(RolePageParam query, Page<RoleResult> page) {
        return ApiResponse.ok(roleCase.page(page, query));
    }

    /**
     * 角色-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：修改",
            failSummary = "角色：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid RoleUpdateParam req) {
        roleCase.update(req);
        return ApiResponse.ok();
    }
}
