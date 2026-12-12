package io.github.jiangbyte.light.system.trigger.http.biz.user;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.system.api.biz.user.IBizUserApi;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserCreateReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserDetailQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserPageQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUnlockReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUpdateReq;
import io.github.jiangbyte.light.system.cases.biz.user.service.IBizUserCase;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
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
public class BizUserController implements IBizUserApi {

    private final IBizUserCase bizUserCase;

    /**
     * 门户用户-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid BizUserCreateReq req) {
        return ApiResponse.ok(bizUserCase.create(req));
    }

    /**
     * 门户用户-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        bizUserCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<BizUserItem> detail(BizUserDetailQuery query) {
        return ApiResponse.ok(bizUserCase.detail(query));
    }

    /**
     * 门户用户-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<BizUserItem>> page(BizUserPageQuery query) {
        return ApiResponse.ok(bizUserCase.page(query));
    }

    /**
     * 门户用户-解锁。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid BizUserUnlockReq req) {
        bizUserCase.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid BizUserUpdateReq req) {
        bizUserCase.update(req);
        return ApiResponse.ok();
    }
}
