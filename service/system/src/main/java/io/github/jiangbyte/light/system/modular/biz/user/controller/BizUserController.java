package io.github.jiangbyte.light.system.modular.biz.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserDetailParam;
import io.github.jiangbyte.light.system.modular.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserUpdateParam;
import io.github.jiangbyte.light.system.modular.biz.user.service.BizUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户用户管理接口。
 */
@RestController
@RequestMapping("/api/v1/biz/user")
@RequiredArgsConstructor
public class BizUserController {

    private final BizUserService bizUserService;

    /**
     * 门户用户-创建。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid BizUserCreateParam req) {
        bizUserService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-删除。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        bizUserService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-详情。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<BizUserResult> detail(BizUserDetailParam query) {
        return ApiResponse.ok(bizUserService.detail(query));
    }

    /**
     * 门户用户-分页列表。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<BizUserResult>> page(BizUserPageParam query, Page<BizUserResult> page) {
        return ApiResponse.ok(bizUserService.page(page, query));
    }

    /**
     * 门户用户-解锁。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid BizUserUnlockParam req) {
        bizUserService.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-更新。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid BizUserUpdateParam req) {
        bizUserService.update(req);
        return ApiResponse.ok();
    }
}
