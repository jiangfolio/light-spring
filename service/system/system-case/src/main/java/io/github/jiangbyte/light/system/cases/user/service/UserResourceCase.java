package io.github.jiangbyte.light.system.cases.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.api.user.result.UserResourcesResult;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.user.adapter.repository.IUserRepository;
import io.github.jiangbyte.light.system.domain.user.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.user.service.IUserService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户资源树与权限码：用户 → 角色 → 资源（启用）。
 */
@Service
@RequiredArgsConstructor
public class UserResourceCase implements IUserResourceCase {

    private final IUserRepository repository;
    private final IUserService domainService;
    private final ICurrentUserPort currentUser;
    private final IRbacCachePort rbacCache;

    /**
     * 查询用户资源树与权限码；user_id 缺省取当前登录人，且仅允许查询本人。
     */
    @Override
    public UserResourcesResult resources(UserResourcesParam query) {
        // 1. 确定目标用户；仅允许查询本人（对齐 gozero，防止越权读取他人资源树/权限）
        long current = currentUser.userId();
        long userId = query.getUser_id() == null ? current : query.getUser_id();
        domainService.assertSelfOnlyResourceQuery(current, userId);
        // 1.1 资源树缓存（按用户代际）：命中即返回（对齐 gozero GetCachedResources）
        long gen = rbacCache.generation(userId);
        UserResourcesResult cached = rbacCache.getResources(userId, gen, UserResourcesResult.class);
        if (cached != null) {
            return cached;
        }
        // 2. 取用户「启用」角色（停用角色不参与资源/权限，对齐 gozero）
        List<Long> rawRoleIds = repository.findRoleIdsByUserId(userId);
        List<Long> roleIds = repository.findEnabledRoleIds(rawRoleIds);
        // 3. 角色批量取资源 ID（去重）
        Set<Long> resourceIds = repository.findResourceIdsByRoleIds(roleIds);
        // 4. 无任何资源时返回空态（保留结构，不静默丢字段）
        UserResourcesResult resp = new UserResourcesResult();
        if (resourceIds.isEmpty()) {
            resp.setResources(new ArrayList<>());
            resp.setPerms(new ArrayList<>());
            return cacheResult(userId, gen, resp);
        }
        // 5. 批量取启用资源（sort/id 升序）
        List<ResourceEntity> bound = repository.findEnabledResourcesByIds(resourceIds);
        if (bound.isEmpty()) {
            resp.setResources(new ArrayList<>());
            resp.setPerms(new ArrayList<>());
            return cacheResult(userId, gen, resp);
        }
        // 6. 补齐启用祖先，避免孤儿抬根破坏菜单树（对齐 gozero expandEnabledAncestors）
        List<ResourceEntity> resources = repository.findEnabledResourcesWithAncestors(resourceIds);
        // 7. 按 sort/id 重排后组装树
        Map<Long, List<ResourceEntity>> byParent =
                resources.stream()
                        .collect(
                                Collectors.groupingBy(
                                        ResourceEntity::getParentId,
                                        LinkedHashMap::new,
                                        Collectors.toList()));
        Set<Long> present =
                resources.stream()
                        .map(ResourceEntity::getId)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        List<ResourceNodeResult> roots = new ArrayList<>();
        for (ResourceEntity row : resources) {
            if (row.getParentId() == 0 || !present.contains(row.getParentId())) {
                roots.add(toNode(row, byParent));
            }
        }
        resp.setResources(roots);
        // 8. 权限码 = 绑定资源中「按钮类型且启用」的 perm_code（对齐 gozero ListPerms）
        resp.setPerms(
                bound.stream()
                        .filter(
                                r ->
                                        "button".equals(r.getType())
                                                && r.getStatus() != null
                                                && r.getStatus() == 1)
                        .map(ResourceEntity::getPermCode)
                        .filter(StrUtil::isNotBlank)
                        .distinct()
                        .toList());
        return cacheResult(userId, gen, resp);
    }

    /**
     * 代际未变时回填资源树缓存并返回（避免覆盖更新后的新代际，对齐 gozero CacheResourcesAt）。
     */
    private UserResourcesResult cacheResult(long userId, long gen, UserResourcesResult resp) {
        if (rbacCache.generation(userId) == gen) {
            rbacCache.setResources(userId, gen, resp);
        }
        return resp;
    }

    /**
     * 资源节点递归组装（分组保留查询顺序）。
     */
    private ResourceNodeResult toNode(
            ResourceEntity row, Map<Long, List<ResourceEntity>> byParent) {
        // 1. 扁平字段交给 MapStruct
        ResourceNodeResult node = BeanUtil.toBean(row, ResourceNodeResult.class);
        node.setPermCode(cn.hutool.core.util.StrUtil.blankToDefault(row.getPermCode(), ""));
        node.setChildren(new java.util.ArrayList<>());
        // 2. 子节点递归挂载
        List<ResourceNodeResult> children = new ArrayList<>();
        for (ResourceEntity child : byParent.getOrDefault(row.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}
