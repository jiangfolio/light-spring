package io.github.jiangbyte.light.system.modular.user.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.modular.user.param.UserDetailParam;
import io.github.jiangbyte.light.system.modular.user.result.UserResult;
import io.github.jiangbyte.light.system.modular.user.param.UserPageParam;
import io.github.jiangbyte.light.system.modular.user.param.UserUnlockParam;
import io.github.jiangbyte.light.system.modular.user.param.UserUpdateParam;
import io.github.jiangbyte.light.system.modular.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统用户管理接口。
 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserController {

    private final UserService userService;

    /**
     * 用户-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：创建",
            failSummary = "用户：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid UserCreateParam req) {
        userService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-删除（需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "用户：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        userService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：查询详情",
            failSummary = "用户：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<UserResult> detail(UserDetailParam query) {
        return ApiResponse.ok(userService.detail(query));
    }

    /**
     * 用户-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "用户：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<UserResult>> page(UserPageParam query, Page<UserResult> page) {
        return ApiResponse.ok(userService.page(page, query));
    }

    /**
     * 用户-解锁。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_UNLOCK, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "unlock",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：unlock",
            failSummary = "用户：unlock失败：#{#safeError}")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid UserUnlockParam req) {
        userService.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：修改",
            failSummary = "用户：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid UserUpdateParam req) {
        userService.update(req);
        return ApiResponse.ok();
    }
}
