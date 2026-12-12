package io.github.jiangbyte.light.system.trigger.http.resource;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceCreateReq;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceDetailQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.api.resource.dto.ResourcePageQuery;
import io.github.jiangbyte.light.system.api.resource.dto.ResourceUpdateReq;
import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 资源 DTO ↔ 领域实体（入站适配层转换），并负责树形结果的组装。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ResourceConvert {

    /**
     * 资源列表/详情行。
     */
    @Mapping(
            target = "permCode",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(res.getPermCode(), \"\"))")
    ResourceItem toItem(ResourceEntity res);

    /**
     * 树节点扁平字段；children 由 {@link #toTree(List)} 递归挂载。
     */
    @Mapping(target = "children", ignore = true)
    @Mapping(
            target = "permCode",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(res.getPermCode(), \"\"))")
    ResourceNode toNode(ResourceEntity res);

    /**
     * 实体列表 → 行列表。
     */
    default List<ResourceItem> toItems(List<ResourceEntity> resources) {
        return resources.stream().map(this::toItem).toList();
    }

    /**
     * 实体分页 → 行分页（保持分页数字字符串契约）。
     */
    default PageResult<ResourceItem> toPage(PageResult<ResourceEntity> result) {
        return PageResult.of(
                toItems(result.getItems()),
                Long.parseLong(result.getPage()),
                Long.parseLong(result.getPageSize()),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 实体扁平列表 → 树：按父分组，父缺失的节点保留为根，不静默丢资源。
     */
    default List<ResourceNode> toTree(List<ResourceEntity> resources) {
        Map<Long, List<ResourceEntity>> byParent =
                resources.stream()
                        .collect(
                                Collectors.groupingBy(
                                        ResourceEntity::getParentId,
                                        LinkedHashMap::new,
                                        Collectors.toList()));
        Set<Long> present =
                resources.stream().map(ResourceEntity::getId).collect(Collectors.toSet());
        List<ResourceNode> roots = new ArrayList<>();
        for (ResourceEntity res : resources) {
            if (res.getParentId() == 0 || !present.contains(res.getParentId())) {
                roots.add(toNode(res, byParent));
            }
        }
        return roots;
    }

    /**
     * 递归挂载子节点。
     */
    default ResourceNode toNode(
            ResourceEntity res, Map<Long, List<ResourceEntity>> byParent) {
        ResourceNode node = toNode(res);
        List<ResourceNode> children = new ArrayList<>();
        for (ResourceEntity child : byParent.getOrDefault(res.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }

    /**
     * 创建入参 → 领域实体（数字字符串解析与默认值在此完成）。
     */
    default ResourceEntity fromCreate(ResourceCreateReq req) {
        ResourceEntity res = new ResourceEntity();
        res.setParentId(IdUtil.toLong(req.getParentId(), "parent_id", 0));
        res.setName(req.getName());
        res.setType(req.getType());
        res.setPermCode(StrUtil.blankToDefault(req.getPermCode(), null));
        res.setPath(StrUtil.blankToDefault(req.getPath(), ""));
        res.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), ""));
        res.setRedirect(StrUtil.blankToDefault(req.getRedirect(), ""));
        res.setRouteName(StrUtil.blankToDefault(req.getRouteName(), ""));
        res.setIcon(StrUtil.blankToDefault(req.getIcon(), ""));
        res.setHidden(IdUtil.toInt(req.getHidden(), "hidden", 0));
        res.setKeepAlive(IdUtil.toInt(req.getKeepAlive(), "keep_alive", 0));
        res.setAffix(IdUtil.toInt(req.getAffix(), "affix", 0));
        res.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        res.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        return res;
    }

    /**
     * 更新入参 → 领域实体：空白字段置 null，表示不更新。
     */
    default ResourceEntity fromUpdate(ResourceUpdateReq req) {
        ResourceEntity patch = new ResourceEntity();
        patch.setId(IdUtil.requireLong(req.getId(), "id"));
        patch.setParentId(
                StrUtil.isBlank(req.getParentId())
                        ? null
                        : IdUtil.toLong(req.getParentId(), "parent_id", 0));
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setType(StrUtil.blankToDefault(req.getType(), null));
        patch.setPermCode(StrUtil.isBlank(req.getPermCode()) ? null : req.getPermCode());
        patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
        patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
        patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
        patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
        patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
        patch.setHidden(
                StrUtil.isBlank(req.getHidden())
                        ? null
                        : IdUtil.toInt(req.getHidden(), "hidden", 0));
        patch.setKeepAlive(
                StrUtil.isBlank(req.getKeepAlive())
                        ? null
                        : IdUtil.toInt(req.getKeepAlive(), "keep_alive", 0));
        patch.setAffix(
                StrUtil.isBlank(req.getAffix()) ? null : IdUtil.toInt(req.getAffix(), "affix", 0));
        patch.setSort(
                StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(req.getStatus())
                        ? null
                        : IdUtil.toInt(req.getStatus(), "status", 1));
        return patch;
    }

    /**
     * 详情查询 → 主键。
     */
    default long detailId(ResourceDetailQuery query) {
        return IdUtil.requireLong(query.getId(), "id");
    }

    /**
     * 批量删除入参 → 主键列表（去重、非法即拒、上限 1000）。
     */
    default List<Long> ids(IdsReq req) {
        return IdUtil.parseIds(req.getIds(), 1000);
    }

    /**
     * 列表/分页查询的 parent_id 解析：空白为不过滤。
     */
    default Long parentId(String raw) {
        return StrUtil.isBlank(raw) ? null : IdUtil.toLong(raw, "parent_id", 0);
    }

    /**
     * 列表/分页/树查询的 status 解析：空白为不过滤。
     */
    default Integer status(String raw) {
        return StrUtil.isBlank(raw) ? null : IdUtil.toInt(raw, "status", 1);
    }

    /**
     * 分页查询参数解析（页码 / 页大小上限）。
     */
    default PageQuery.ResolvedPage page(ResourcePageQuery query) {
        return PageQuery.of(query.getPage(), query.getPage_size());
    }
}
