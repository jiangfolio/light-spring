package io.github.jiangbyte.light.system.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.user.dto.UserCreateReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserDetailQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserItem;
import io.github.jiangbyte.light.system.modular.user.dto.UserPageQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserUnlockReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserUpdateReq;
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
public class UserController {

    private final UserService userService;

    /**
     * 用户-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid UserCreateReq req) {
        return ApiResponse.ok(userService.create(req));
    }

    /**
     * 用户-删除（需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        userService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<UserItem> detail(UserDetailQuery query) {
        return ApiResponse.ok(userService.detail(query));
    }

    /**
     * 用户-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<UserItem>> page(UserPageQuery query) {
        return ApiResponse.ok(userService.page(query));
    }

    /**
     * 用户-解锁。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_UNLOCK, type = "system")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid UserUnlockReq req) {
        userService.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid UserUpdateReq req) {
        userService.update(req);
        return ApiResponse.ok();
    }
}
