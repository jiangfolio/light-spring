package io.github.jiangbyte.light.system.modular.org.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.common.response.ItemsResult;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgDetailParam;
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

/**
 * 组织管理接口。
 */
@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
@AuditLog(module = "组织")
public class OrgController {

    private final OrgService orgService;

    /**
     * 组织-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：创建",
            failSummary = "组织：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid OrgCreateParam req) {
        orgService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 组织-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "组织：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        orgService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 组织-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：查询详情",
            failSummary = "组织：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<OrgResult> detail(OrgDetailParam query) {
        return ApiResponse.ok(orgService.detail(query));
    }

    /**
     * 组织-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "组织：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<OrgResult>> page(OrgPageParam query, Page<OrgResult> page) {
        return ApiResponse.ok(orgService.page(page, query));
    }

    /**
     * 组织-树形列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_TREE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "查询树",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "组织：查询树",
            failSummary = "组织：查询树失败：#{#safeError}")
    @GetMapping("/tree")
    public ApiResponse<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query) {
        return ApiResponse.ok(ItemsResult.of(orgService.tree(query)));
    }

    /**
     * 组织-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "组织",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "组织：修改",
            failSummary = "组织：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateParam req) {
        orgService.update(req);
        return ApiResponse.ok();
    }
}
