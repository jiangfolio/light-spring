package io.github.jiangbyte.light.system.trigger.http.role;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.role.IRoleApi;
import io.github.jiangbyte.light.system.api.role.param.RoleCreateParam;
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
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 角色管理接口。
 */
@Tag(name = "角色管理接口")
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
    @SaCheckPermission(value = "system:role:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：创建",
            failSummary = "角色：创建失败：#{#safeError}")
    @Operation(summary = "角色-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid RoleCreateParam req) {
        roleCase.create(req);
        return Result.success();
    }

    /**
     * 角色-删除。
     */
    @Override
    @SaCheckPermission(value = "system:role:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "角色：删除失败：#{#safeError}")
    @Operation(summary = "角色-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        roleCase.delete(req);
        return Result.success();
    }

    /**
     * 角色-详情。
     */
    @Override
    @SaCheckPermission(value = "system:role:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "角色：查询详情",
            failSummary = "角色：查询详情失败：#{#safeError}")
    @Operation(summary = "角色-详情")
    @GetMapping("/detail")
    public Result<RoleResult> detail(IdParam query) {
        return Result.success(roleCase.detail(query));
    }

    /**
     * 角色-分页列表。
     */
    @Override
    @SaCheckPermission(value = "system:role:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "角色：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "角色：分页查询失败：#{#safeError}")
    @Operation(summary = "角色-分页列表")
    @GetMapping("/page")
    public Result<Page<RoleResult>> page(RolePageParam query, Page<RoleResult> page) {
        return Result.success(roleCase.page(page, query));
    }

    /**
     * 角色-更新。
     */
    @Override
    @SaCheckPermission(value = "system:role:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：修改",
            failSummary = "角色：修改失败：#{#safeError}")
    @Operation(summary = "角色-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid RoleUpdateParam req) {
        roleCase.update(req);
        return Result.success();
    }
}
