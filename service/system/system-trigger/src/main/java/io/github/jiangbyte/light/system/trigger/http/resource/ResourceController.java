package io.github.jiangbyte.light.system.trigger.http.resource;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.resource.IResourceApi;
import io.github.jiangbyte.light.system.api.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceDetailParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.api.resource.param.ResourceUpdateParam;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.cases.resource.service.IResourceCase;
import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.types.page.PageParam;
import io.github.jiangbyte.light.types.page.PageResult;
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
 * 资源管理接口。
 */
@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
public class ResourceController implements IResourceApi {

    private final IResourceCase resourceCase;

    /**
     * 资源-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid ResourceCreateParam req) {
        resourceCase.create(fromCreate(req));
        return ApiResponse.ok();
    }

    /**
     * 资源-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        resourceCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 资源-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<ResourceResult> detail(ResourceDetailParam query) {
        return ApiResponse.ok(toItem(resourceCase.detail(query.getId())));
    }

    /**
     * 资源-列表（data.items，对齐 gozero）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_LIST, type = "system")
    @GetMapping("/list")
    public ApiResponse<ItemsResult<ResourceResult>> list(ResourceListParam query) {
        return ApiResponse.ok(
                ItemsResult.of(
                        toItems(
                                resourceCase.list(
                                        query.getParent_id(),
                                        query.getType(),
                                        query.getName(),
                                        query.getStatus()))));
    }

    /**
     * 资源-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<ResourceResult>> page(ResourcePageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        return ApiResponse.ok(
                toPage(
                        resourceCase.page(
                                page.page(),
                                page.pageSize(),
                                query.getName(),
                                query.getType(),
                                query.getParent_id(),
                                query.getStatus())));
    }

    /**
     * 资源-树形列表（data.items，对齐 gozero ResourceTreeResp）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResult<ResourceNodeResult>> tree(ResourceTreeParam query) {
        return ApiResponse.ok(
                ItemsResult.of(
                        toTree(
                                resourceCase.tree(
                                        query.getName(), query.getType(), query.getStatus()))));
    }

    /**
     * 资源-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_RESOURCE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ResourceUpdateParam req) {
        resourceCase.update(fromUpdate(req));
        return ApiResponse.ok();
    }

    /**
     * 创建入参 → 领域实体。
     */
    private ResourceEntity fromCreate(ResourceCreateParam req) {
        ResourceEntity res = new ResourceEntity();
        res.setParentId(req.getParentId() == null ? 0L : req.getParentId());
        res.setName(req.getName());
        res.setType(req.getType());
        res.setPermCode(StrUtil.blankToDefault(req.getPermCode(), null));
        res.setPath(StrUtil.blankToDefault(req.getPath(), ""));
        res.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), ""));
        res.setRedirect(StrUtil.blankToDefault(req.getRedirect(), ""));
        res.setRouteName(StrUtil.blankToDefault(req.getRouteName(), ""));
        res.setIcon(StrUtil.blankToDefault(req.getIcon(), ""));
        res.setHidden(req.getHidden() == null ? 0 : req.getHidden());
        res.setKeepAlive(req.getKeepAlive() == null ? 0 : req.getKeepAlive());
        res.setAffix(req.getAffix() == null ? 0 : req.getAffix());
        res.setSort(req.getSort() == null ? 0 : req.getSort());
        res.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        return res;
    }

    /**
     * 更新入参 → 领域实体（空白字段不更新）。
     */
    private ResourceEntity fromUpdate(ResourceUpdateParam req) {
        ResourceEntity patch = new ResourceEntity();
        patch.setId(req.getId());
        patch.setParentId(req.getParentId());
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setType(StrUtil.blankToDefault(req.getType(), null));
        patch.setPermCode(req.getPermCode());
        patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
        patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
        patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
        patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
        patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
        patch.setHidden(req.getHidden());
        patch.setKeepAlive(req.getKeepAlive());
        patch.setAffix(req.getAffix());
        patch.setSort(req.getSort());
        patch.setStatus(req.getStatus());
        return patch;
    }

    private ResourceResult toItem(ResourceEntity res) {
        ResourceResult item = BeanUtil.toBean(res, ResourceResult.class);
        item.setPermCode(StrUtil.blankToDefault(res.getPermCode(), ""));
        return item;
    }

    private List<ResourceResult> toItems(List<ResourceEntity> resources) {
        return resources.stream().map(this::toItem).toList();
    }

    private PageResult<ResourceResult> toPage(PageResult<ResourceEntity> result) {
        return result.withItems(toItems(result.getItems()));
    }

    private ResourceNodeResult toNode(ResourceEntity res) {
        ResourceNodeResult node = BeanUtil.toBean(res, ResourceNodeResult.class);
        node.setPermCode(StrUtil.blankToDefault(res.getPermCode(), ""));
        node.setChildren(new ArrayList<>());
        return node;
    }

    /**
     * 实体扁平列表 → 树：按父分组，父缺失的节点保留为根。
     */
    private List<ResourceNodeResult> toTree(List<ResourceEntity> resources) {
        Map<Long, List<ResourceEntity>> byParent =
                resources.stream()
                        .collect(
                                Collectors.groupingBy(
                                        ResourceEntity::getParentId,
                                        LinkedHashMap::new,
                                        Collectors.toList()));
        Set<Long> present =
                resources.stream().map(ResourceEntity::getId).collect(Collectors.toSet());
        List<ResourceNodeResult> roots = new ArrayList<>();
        for (ResourceEntity res : resources) {
            if (res.getParentId() == 0 || !present.contains(res.getParentId())) {
                roots.add(toNode(res, byParent));
            }
        }
        return roots;
    }

    private ResourceNodeResult toNode(
            ResourceEntity res, Map<Long, List<ResourceEntity>> byParent) {
        ResourceNodeResult node = toNode(res);
        List<ResourceNodeResult> children = new ArrayList<>();
        for (ResourceEntity child : byParent.getOrDefault(res.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}