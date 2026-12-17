package io.github.jiangbyte.light.system.trigger.http.user;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.user.IUserApi;
import io.github.jiangbyte.light.system.api.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.api.user.param.UserDetailParam;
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

/**
 * 系统用户管理接口。
 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController implements IUserApi {

    private final IUserCase userCase;

    /**
     * 用户-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid UserCreateParam req) {
        userCase.create(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-删除（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        userCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<UserResult> detail(UserDetailParam query) {
        return ApiResponse.ok(userCase.detail(query));
    }

    /**
     * 用户-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<UserResult>> page(UserPageParam query, Page<UserResult> page) {
        return ApiResponse.ok(userCase.page(page, query));
    }

    /**
     * 用户-解锁。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_UNLOCK, type = "system")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid UserUnlockParam req) {
        userCase.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid UserUpdateParam req) {
        userCase.update(req);
        return ApiResponse.ok();
    }
}
