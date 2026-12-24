package io.github.jiangbyte.light.system.trigger.http.user;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.user.IUserApi;
import io.github.jiangbyte.light.system.api.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.api.user.result.UserResult;
import io.github.jiangbyte.light.system.api.user.param.UserPageParam;
import io.github.jiangbyte.light.system.api.user.param.UserUnlockParam;
import io.github.jiangbyte.light.system.api.user.param.UserUpdateParam;
import io.github.jiangbyte.light.system.cases.user.service.IUserCase;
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
 * 系统用户管理接口。
 */
@Tag(name = "系统用户管理接口")
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserController implements IUserApi {

    private final IUserCase userCase;

    /**
     * 用户-创建。
     */
    @Override
    @SaCheckPermission(value = "system:user:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：创建",
            failSummary = "用户：创建失败：#{#safeError}")
    @Operation(summary = "用户-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid UserCreateParam req) {
        userCase.create(req);
        return Result.success();
    }

    /**
     * 用户-删除（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = "system:user:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "用户：删除失败：#{#safeError}")
    @Operation(summary = "用户-删除（需二次确认）")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        userCase.delete(req);
        return Result.success();
    }

    /**
     * 用户-详情。
     */
    @Override
    @SaCheckPermission(value = "system:user:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：查询详情",
            failSummary = "用户：查询详情失败：#{#safeError}")
    @Operation(summary = "用户-详情")
    @GetMapping("/detail")
    public Result<UserResult> detail(IdParam query) {
        return Result.success(userCase.detail(query));
    }

    /**
     * 用户-分页列表。
     */
    @Override
    @SaCheckPermission(value = "system:user:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "用户：分页查询失败：#{#safeError}")
    @Operation(summary = "用户-分页列表")
    @GetMapping("/page")
    public Result<Page<UserResult>> page(UserPageParam query, Page<UserResult> page) {
        return Result.success(userCase.page(page, query));
    }

    /**
     * 用户-解锁。
     */
    @Override
    @SaCheckPermission(value = "system:user:unlock", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "unlock",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：unlock",
            failSummary = "用户：unlock失败：#{#safeError}")
    @Operation(summary = "用户-解锁")
    @NoRepeat
    @PostMapping("/unlock")
    public Result<Void> unlock(@RequestBody @Valid UserUnlockParam req) {
        userCase.unlock(req);
        return Result.success();
    }

    /**
     * 用户-更新。
     */
    @Override
    @SaCheckPermission(value = "system:user:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：修改",
            failSummary = "用户：修改失败：#{#safeError}")
    @Operation(summary = "用户-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid UserUpdateParam req) {
        userCase.update(req);
        return Result.success();
    }
}
