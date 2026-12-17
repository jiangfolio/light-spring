package io.github.jiangbyte.light.system.trigger.http.org;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.TreeUtil;
import io.github.jiangbyte.light.system.api.org.IOrgApi;
import io.github.jiangbyte.light.system.api.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.api.org.param.OrgDetailParam;
import io.github.jiangbyte.light.system.api.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.api.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.api.org.param.OrgUpdateParam;
import io.github.jiangbyte.light.system.api.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.api.org.result.OrgResult;
import io.github.jiangbyte.light.system.cases.org.service.IOrgCase;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.types.perm.Perm;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.types.response.ItemsResult;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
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
public class OrgController implements IOrgApi {

    private final IOrgCase orgCase;

    @Override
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
        orgCase.create(
                req.getParentId(),
                req.getName(),
                req.getCode(),
                req.getSort(),
                req.getStatus());
        return ApiResponse.ok();
    }

    @Override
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
        orgCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    @Override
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
        return ApiResponse.ok(
                BeanUtil.toBean(orgCase.detail(query.getId()), OrgResult.class));
    }

    @Override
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
        Page<OrgEntity> source =
                orgCase.page(page, query.getName(), query.getCode(), query.getStatus());
        Page<OrgResult> result = BeanUtil.toBean(source, Page.class);
        result.setRecords(
                source.getRecords().stream()
                        .map(org -> BeanUtil.toBean(org, OrgResult.class))
                        .toList());
        return ApiResponse.ok(result);
    }

    @Override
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
        List<OrgEntity> orgs =
                orgCase.tree(query.getName(), query.getCode(), query.getStatus());
        Set<Long> present = orgs.stream().map(OrgEntity::getId).collect(Collectors.toSet());
        List<OrgNodeResult> nodes =
                orgs.stream()
                        .map(
                                org -> {
                                    OrgNodeResult node =
                                            BeanUtil.toBean(org, OrgNodeResult.class);
                                    if (org.getParentId() != 0
                                            && !present.contains(org.getParentId())) {
                                        node.setParentId(0L);
                                    }
                                    return node;
                                })
                        .toList();
        List<OrgNodeResult> tree =
                TreeUtil.build(
                        nodes,
                        0L,
                        OrgNodeResult::getParentId,
                        OrgNodeResult::getId,
                        OrgNodeResult::setChildren);
        return ApiResponse.ok(ItemsResult.of(tree));
    }

    @Override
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
        orgCase.update(
                req.getId(),
                req.getParentId(),
                req.getName(),
                req.getCode(),
                req.getSort(),
                req.getStatus());
        return ApiResponse.ok();
    }

}
