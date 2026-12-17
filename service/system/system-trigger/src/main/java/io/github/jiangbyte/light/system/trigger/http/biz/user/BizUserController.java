package io.github.jiangbyte.light.system.trigger.http.biz.user;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.system.api.biz.user.IBizUserApi;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserDetailParam;
import io.github.jiangbyte.light.system.api.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUpdateParam;
import io.github.jiangbyte.light.system.cases.biz.user.service.IBizUserCase;
import io.github.jiangbyte.light.system.types.perm.Perm;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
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
@AuditLog(module = "门户用户")
public class BizUserController implements IBizUserApi {

    private final IBizUserCase bizUserCase;

    /**
     * 门户用户-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：创建",
            failSummary = "门户用户：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid BizUserCreateParam req) {
        bizUserCase.create(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "门户用户：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        bizUserCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：查询详情",
            failSummary = "门户用户：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<BizUserResult> detail(BizUserDetailParam query) {
        return ApiResponse.ok(bizUserCase.detail(query));
    }

    /**
     * 门户用户-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "门户用户：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<BizUserResult>> page(
            BizUserPageParam query, Page<BizUserResult> page) {
        return ApiResponse.ok(bizUserCase.page(page, query));
    }

    /**
     * 门户用户-解锁。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "unlock",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：unlock",
            failSummary = "门户用户：unlock失败：#{#safeError}")
    @PostMapping("/unlock")
    public ApiResponse<Void> unlock(@RequestBody @Valid BizUserUnlockParam req) {
        bizUserCase.unlock(req);
        return ApiResponse.ok();
    }

    /**
     * 门户用户-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.BIZ_USER_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：修改",
            failSummary = "门户用户：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid BizUserUpdateParam req) {
        bizUserCase.update(req);
        return ApiResponse.ok();
    }
}
