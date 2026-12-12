package io.github.jiangbyte.light.system.modular.biz.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserCreateReq;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserDetailQuery;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserPageQuery;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserUnlockReq;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserUpdateReq;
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
    public ApiResponse<IdResp> create(@RequestBody @Valid BizUserCreateReq req) {
        return ApiResponse.ok(bizUserService.create(req));
    }

    /**
     * 门户用户-删除。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        bizUserService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-详情。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<BizUserItem> detail(BizUserDetailQuery query) {
        return ApiResponse.ok(bizUserService.detail(query));
    }

    /**
     * 门户用户-分页列表。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<BizUserItem>> page(BizUserPageQuery query) {
        return ApiResponse.ok(bizUserService.page(query));
    }

    /**
     * 门户用户-解锁。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid BizUserUnlockReq req) {
        bizUserService.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-更新。
     */
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid BizUserUpdateReq req) {
        bizUserService.update(req);
        return ApiResponse.ok();
    }
}
