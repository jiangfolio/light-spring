package io.github.jiangbyte.light.system.trigger.http.resource;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.resource.IResourceApi;
import io.github.jiangbyte.light.system.api.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceUpdateParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.cases.resource.service.IResourceCase;
import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.shared.core.response.ItemsResult;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 资源管理接口。
 */
@Tag(name = "资源管理接口")
@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
@AuditLog(module = "资源")
public class ResourceController implements IResourceApi {

    private final IResourceCase resourceCase;

    /**
     * 资源-创建。
     */
    @Override
    @SaCheckPermission(value = "system:resource:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "资源：创建",
            failSummary = "资源：创建失败：#{#safeError}")
    @Operation(summary = "资源-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid ResourceCreateParam req) {
        ResourceEntity resource = BeanUtil.toBean(req, ResourceEntity.class);
        resource.setParentId(req.getParentId() == null ? 0L : req.getParentId());
        resource.setPermCode(StrUtil.blankToDefault(req.getPermCode(), null));
        resource.setPath(StrUtil.blankToDefault(req.getPath(), ""));
        resource.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), ""));
        resource.setRedirect(StrUtil.blankToDefault(req.getRedirect(), ""));
        resource.setRouteName(StrUtil.blankToDefault(req.getRouteName(), ""));
        resource.setIcon(StrUtil.blankToDefault(req.getIcon(), ""));
        resource.setHidden(req.getHidden() == null ? 0 : req.getHidden());
        resource.setKeepAlive(req.getKeepAlive() == null ? 0 : req.getKeepAlive());
        resource.setAffix(req.getAffix() == null ? 0 : req.getAffix());
        resource.setSort(req.getSort() == null ? 0 : req.getSort());
        resource.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        resourceCase.create(resource);
        return Result.success();
    }

    /**
     * 资源-删除。
     */
    @Override
    @SaCheckPermission(value = "system:resource:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "资源：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "资源：删除失败：#{#safeError}")
    @Operation(summary = "资源-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        resourceCase.delete(req.getIds());
        return Result.success();
    }

    /**
     * 资源-详情。
     */
    @Override
    @SaCheckPermission(value = "system:resource:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "资源：查询详情",
            failSummary = "资源：查询详情失败：#{#safeError}")
    @Operation(summary = "资源-详情")
    @GetMapping("/detail")
    public Result<ResourceResult> detail(IdParam query) {
        ResourceEntity resource = resourceCase.detail(query.getId());
        ResourceResult item = BeanUtil.toBean(resource, ResourceResult.class);
        item.setPermCode(StrUtil.blankToDefault(resource.getPermCode(), ""));
        return Result.success(item);
    }

    /**
     * 资源-列表。
     */
    @Override
    @SaCheckPermission(value = "system:resource:list", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "查询列表",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "资源：查询列表",
            failSummary = "资源：查询列表失败：#{#safeError}")
    @Operation(summary = "资源-列表")
    @GetMapping("/list")
    public Result<ItemsResult<ResourceResult>> list(ResourceListParam query) {
        List<ResourceEntity> resources =
                resourceCase.list(
                        query.getParentId(),
                        query.getType(),
                        query.getName(),
                        query.getStatus());
        List<ResourceResult> items =
                resources.stream()
                        .map(
                                resource -> {
                                    ResourceResult item =
                                            BeanUtil.toBean(resource, ResourceResult.class);
                                    item.setPermCode(
                                            StrUtil.blankToDefault(resource.getPermCode(), ""));
                                    return item;
                                })
                        .toList();
        return Result.success(ItemsResult.of(items));
    }

    /**
     * 资源-分页列表。
     */
    @Override
    @SaCheckPermission(value = "system:resource:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "资源：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "资源：分页查询失败：#{#safeError}")
    @Operation(summary = "资源-分页列表")
    @GetMapping("/page")
    public Result<Page<ResourceResult>> page(
            ResourcePageParam query, Page<ResourceResult> page) {
        Page<ResourceEntity> source =
                resourceCase.page(
                        page,
                        query.getName(),
                        query.getType(),
                        query.getParentId(),
                        query.getStatus());
        Page<ResourceResult> result = BeanUtil.toBean(source, Page.class);
        result.setRecords(
                source.getRecords().stream()
                        .map(
                                resource -> {
                                    ResourceResult item =
                                            BeanUtil.toBean(resource, ResourceResult.class);
                                    item.setPermCode(
                                            StrUtil.blankToDefault(resource.getPermCode(), ""));
                                    return item;
                                })
                        .toList());
        return Result.success(result);
    }

    /**
     * 资源-树形列表。
     */
    @Override
    @SaCheckPermission(value = "system:resource:tree", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "查询树",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "资源：查询树",
            failSummary = "资源：查询树失败：#{#safeError}")
    @Operation(summary = "资源-树形列表")
    @GetMapping("/tree")
    public Result<ItemsResult<ResourceNodeResult>> tree(ResourceTreeParam query) {
        List<ResourceEntity> resources =
                resourceCase.tree(query.getName(), query.getType(), query.getStatus());
        Set<Long> present = resources.stream().map(ResourceEntity::getId).collect(Collectors.toSet());
        List<ResourceNodeResult> nodes =
                resources.stream()
                        .map(
                                resource -> {
                                    ResourceNodeResult node =
                                            BeanUtil.toBean(resource, ResourceNodeResult.class);
                                    node.setPermCode(
                                            StrUtil.blankToDefault(resource.getPermCode(), ""));
                                    if (resource.getParentId() != 0
                                            && !present.contains(resource.getParentId())) {
                                        node.setParentId(0L);
                                    }
                                    return node;
                                })
                        .toList();
        List<ResourceNodeResult> tree =
                TreeUtil.build(
                        nodes,
                        0L,
                        ResourceNodeResult::getId,
                        ResourceNodeResult::getParentId,
                        ResourceNodeResult::setChildren);
        return Result.success(ItemsResult.of(tree));
    }

    /**
     * 资源-更新。
     */
    @Override
    @SaCheckPermission(value = "system:resource:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "资源",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "资源：修改",
            failSummary = "资源：修改失败：#{#safeError}")
    @Operation(summary = "资源-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid ResourceUpdateParam req) {
        ResourceEntity patch = BeanUtil.toBean(req, ResourceEntity.class);
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setType(StrUtil.blankToDefault(req.getType(), null));
        patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
        patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
        patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
        patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
        patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
        resourceCase.update(patch);
        return Result.success();
    }

}
