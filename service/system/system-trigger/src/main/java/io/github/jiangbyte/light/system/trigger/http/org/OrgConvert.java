package io.github.jiangbyte.light.system.trigger.http.org;

import io.github.jiangbyte.light.system.api.org.dto.OrgItem;
import io.github.jiangbyte.light.system.api.org.dto.OrgNode;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import io.github.jiangbyte.light.types.page.PageResult;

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
 * 组织领域实体 → 出站 DTO（入站适配层转换），并负责树形结果的组装。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface OrgConvert {

    /**
     * 组织列表/详情行。
     */
    OrgItem toItem(OrgEntity org);

    /**
     * 树节点扁平字段；children 由 {@link #toTree(List)} 递归挂载。
     */
    @Mapping(target = "children", ignore = true)
    OrgNode toNode(OrgEntity org);

    /**
     * 实体列表 → 行列表。
     */
    default List<OrgItem> toItems(List<OrgEntity> orgs) {
        return orgs.stream().map(this::toItem).toList();
    }

    /**
     * 实体分页 → 行分页（保持分页数字字符串契约）。
     */
    default PageResult<OrgItem> toPage(PageResult<OrgEntity> result) {
        return PageResult.of(
                toItems(result.getItems()),
                Long.parseLong(result.getPage()),
                Long.parseLong(result.getPageSize()),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 实体扁平列表 → 树：按父分组，父缺失的节点保留为根，不静默丢弃组织。
     */
    default List<OrgNode> toTree(List<OrgEntity> orgs) {
        Map<Long, List<OrgEntity>> byParent =
                orgs.stream()
                        .collect(
                                Collectors.groupingBy(
                                        OrgEntity::getParentId,
                                        LinkedHashMap::new,
                                        Collectors.toList()));
        Set<Long> present = orgs.stream().map(OrgEntity::getId).collect(Collectors.toSet());
        List<OrgNode> roots = new ArrayList<>();
        for (OrgEntity org : orgs) {
            if (org.getParentId() == 0 || !present.contains(org.getParentId())) {
                roots.add(toNode(org, byParent));
            }
        }
        return roots;
    }

    /**
     * 递归挂载子节点。
     */
    default OrgNode toNode(OrgEntity org, Map<Long, List<OrgEntity>> byParent) {
        OrgNode node = toNode(org);
        List<OrgNode> children = new ArrayList<>();
        for (OrgEntity child : byParent.getOrDefault(org.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}
