package io.github.jiangbyte.light.system.modular.org.controller;

import io.github.jiangbyte.light.common.core.response.IdParam;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.common.core.response.ItemsResult;
import io.github.jiangbyte.light.system.modular.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.modular.org.result.OrgResult;
import io.github.jiangbyte.light.system.modular.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.modular.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgUpdateParam;
import io.github.jiangbyte.light.system.modular.org.service.OrgService;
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
 * 组织管理接口。
 */
@Tag(name = "组织管理接口")
@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
@AuditLog(module = "组织")
public class OrgController {

    private final OrgService orgService;

    /**
     * 组织-创建。
     */
    @SaCheckPermission(value = "system:org:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：创建",
            failSummary = "组织：创建失败：#{#safeError}")
    @Operation(summary = "组织-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid OrgCreateParam req) {
        orgService.create(req);
        return Result.success();
    }

    /**
     * 组织-删除。
     */
    @SaCheckPermission(value = "system:org:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "组织：删除失败：#{#safeError}")
    @Operation(summary = "组织-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        orgService.delete(req);
        return Result.success();
    }

    /**
     * 组织-详情。
     */
    @SaCheckPermission(value = "system:org:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：查询详情",
            failSummary = "组织：查询详情失败：#{#safeError}")
    @Operation(summary = "组织-详情")
    @GetMapping("/detail")
    public Result<OrgResult> detail(IdParam query) {
        return Result.success(orgService.detail(query));
    }

    /**
     * 组织-分页列表。
     */
    @SaCheckPermission(value = "system:org:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "组织：分页查询失败：#{#safeError}")
    @Operation(summary = "组织-分页列表")
    @GetMapping("/page")
    public Result<Page<OrgResult>> page(OrgPageParam query, Page<OrgResult> page) {
        return Result.success(orgService.page(page, query));
    }

    /**
     * 组织-树形列表。
     */
    @SaCheckPermission(value = "system:org:tree", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "查询树",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：查询树",
            failSummary = "组织：查询树失败：#{#safeError}")
    @Operation(summary = "组织-树形列表")
    @GetMapping("/tree")
    public Result<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query) {
        return Result.success(ItemsResult.of(orgService.tree(query)));
    }

    /**
     * 组织-更新。
     */
    @SaCheckPermission(value = "system:org:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：修改",
            failSummary = "组织：修改失败：#{#safeError}")
    @Operation(summary = "组织-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid OrgUpdateParam req) {
        orgService.update(req);
        return Result.success();
    }
}
