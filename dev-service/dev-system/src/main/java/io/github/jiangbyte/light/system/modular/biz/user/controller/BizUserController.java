package io.github.jiangbyte.light.system.modular.biz.user.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.common.core.response.IdParam;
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
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 门户用户管理接口。
 */
@Tag(name = "门户用户管理接口")
@RestController
@RequestMapping("/api/v1/biz/user")
@RequiredArgsConstructor
@AuditLog(module = "门户用户")
public class BizUserController {

    private final BizUserService bizUserService;

    /**
     * 门户用户-创建。
     */
    @SaCheckPermission(value = "biz:user:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：创建",
            failSummary = "门户用户：创建失败：#{#safeError}")
    @Operation(summary = "门户用户-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid BizUserCreateParam req) {
        bizUserService.create(req);
        return Result.success();
    }

    /**
     * 门户用户-删除。
     */
    @SaCheckPermission(value = "biz:user:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "门户用户：删除失败：#{#safeError}")
    @Operation(summary = "门户用户-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        bizUserService.delete(req);
        return Result.success();
    }

    /**
     * 门户用户-详情。
     */
    @SaCheckPermission(value = "biz:user:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：查询详情",
            failSummary = "门户用户：查询详情失败：#{#safeError}")
    @Operation(summary = "门户用户-详情")
    @GetMapping("/detail")
    public Result<BizUserResult> detail(IdParam query) {
        return Result.success(bizUserService.detail(query));
    }

    /**
     * 门户用户-分页列表。
     */
    @SaCheckPermission(value = "biz:user:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "门户用户：分页查询失败：#{#safeError}")
    @Operation(summary = "门户用户-分页列表")
    @GetMapping("/page")
    public Result<Page<BizUserResult>> page(BizUserPageParam query, Page<BizUserResult> page) {
        return Result.success(bizUserService.page(page, query));
    }

    /**
     * 门户用户-解锁。
     */
    @SaCheckPermission(value = "biz:user:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "unlock",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：unlock",
            failSummary = "门户用户：unlock失败：#{#safeError}")
    @Operation(summary = "门户用户-解锁")
    @NoRepeat
    @PostMapping("/unlock")
    public Result<Void> unlock(@RequestBody @Valid BizUserUnlockParam req) {
        bizUserService.unlock(req);
        return Result.success();
    }

    /**
     * 门户用户-更新。
     */
    @SaCheckPermission(value = "biz:user:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "门户用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "门户用户：修改",
            failSummary = "门户用户：修改失败：#{#safeError}")
    @Operation(summary = "门户用户-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid BizUserUpdateParam req) {
        bizUserService.update(req);
        return Result.success();
    }
}
