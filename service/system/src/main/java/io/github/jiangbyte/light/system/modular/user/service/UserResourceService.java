package io.github.jiangbyte.light.system.modular.user.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.modular.resource.convert.ResourceConvert;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import io.github.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import io.github.jiangbyte.light.system.modular.user.dto.UserResourcesQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserResourcesResp;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;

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
public class UserResourceService {

    private final RelUserRoleMapper userRoleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysRoleMapper roleMapper;
    private final SysResourceMapper resourceMapper;
    private final ResourceConvert resourceConvert;
    private final RbacCache rbacCache;

    /**
     * 查询用户资源树与权限码；user_id 缺省取当前登录人，且仅允许查询本人。
     */
    public UserResourcesResp resources(UserResourcesQuery query) {
        // 1. 确定目标用户；仅允许查询本人（对齐 gozero，防止越权读取他人资源树/权限）
        long current = CurrentUser.userId();
        long userId =
                StrUtil.isBlank(query.getUser_id())
                        ? current
                        : IdUtil.requireLong(query.getUser_id(), "user_id");
        if (userId != current) {
            throw BizException.forbidden("只能查询本人资源");
        }
        // 1.1 资源树缓存（按用户代际）：命中即返回（对齐 gozero GetCachedResources）
        long gen = rbacCache.generation(userId);
        UserResourcesResp cached = rbacCache.getResources(userId, gen, UserResourcesResp.class);
        if (cached != null) {
            return cached;
        }
        // 2. 取用户「启用」角色（停用角色不参与资源/权限，对齐 gozero）
        List<Long> rawRoleIds =
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getRoleId)
                                        .eq(RelUserRole::getUserId, userId))
                        .stream()
                        .map(RelUserRole::getRoleId)
                        .distinct()
                        .toList();
        List<Long> roleIds = new ArrayList<>();
        for (int i = 0; i < rawRoleIds.size(); i += 500) {
            List<Long> chunk = rawRoleIds.subList(i, Math.min(i + 500, rawRoleIds.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getId)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(r -> roleIds.add(r.getId()));
        }
        // 3. 角色批量取资源 ID（去重，500 一批）
        Set<Long> resourceIds = new LinkedHashSet<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(row -> resourceIds.add(row.getResourceId()));
        }
        // 4. 无任何资源时返回空态（保留结构，不静默丢字段）
        UserResourcesResp resp = new UserResourcesResp();
        if (resourceIds.isEmpty()) {
            resp.setResources(new ArrayList<>());
            resp.setPerms(new ArrayList<>());
            return cacheResult(userId, gen, resp);
        }
        // 5. 批量取启用资源（500 一批，排序 sort 升序）
        List<Long> idList = new ArrayList<>(resourceIds);
        Map<Long, SysResource> bound = new LinkedHashMap<>();
        for (int i = 0; i < idList.size(); i += 500) {
            resourceMapper
                    .selectList(
                            new LambdaQueryWrapper<SysResource>()
                                    .in(SysResource::getId, idList.subList(i, Math.min(i + 500, idList.size())))
                                    .eq(SysResource::getStatus, 1)
                                    .orderByAsc(SysResource::getSort)
                                    .orderByAsc(SysResource::getId))
                    .forEach(row -> bound.put(row.getId(), row));
        }
        if (bound.isEmpty()) {
            resp.setResources(new ArrayList<>());
            resp.setPerms(new ArrayList<>());
            return cacheResult(userId, gen, resp);
        }
        // 6. 补齐启用祖先，避免孤儿抬根破坏菜单树（对齐 gozero expandEnabledAncestors）
        Map<Long, SysResource> resources = new LinkedHashMap<>(bound);
        expandEnabledAncestors(resources);
        // 7. 按 sort/id 重排后组装树
        List<SysResource> ordered =
                resources.values().stream()
                        .sorted(
                                java.util.Comparator.comparing(
                                                (SysResource r) -> r.getSort() == null ? 0 : r.getSort())
                                        .thenComparing(r -> r.getId() == null ? 0L : r.getId()))
                        .toList();
        Map<Long, List<SysResource>> byParent =
                ordered.stream()
                        .collect(
                                Collectors.groupingBy(
                                        SysResource::getParentId, LinkedHashMap::new, Collectors.toList()));
        Set<Long> present = resources.keySet();
        List<ResourceNode> roots = new ArrayList<>();
        for (SysResource row : ordered) {
            if (row.getParentId() == 0 || !present.contains(row.getParentId())) {
                roots.add(toNode(row, byParent));
            }
        }
        resp.setResources(roots);
        // 8. 权限码 = 绑定资源中「按钮类型且启用」的 perm_code（对齐 gozero ListPerms）
        resp.setPerms(
                bound.values().stream()
                        .filter(
                                r -> "button".equals(r.getType()) && r.getStatus() != null && r.getStatus() == 1)
                        .map(SysResource::getPermCode)
                        .filter(StrUtil::isNotBlank)
                        .distinct()
                        .toList());
        return cacheResult(userId, gen, resp);
    }

    /**
     * 补齐启用的祖先资源（BFS，禁止循环单查）。
     */
    private void expandEnabledAncestors(Map<Long, SysResource> resources) {
        Set<Long> visited = new java.util.HashSet<>(resources.keySet());
        List<Long> pending =
                resources.values().stream()
                        .map(SysResource::getParentId)
                        .filter(p -> p != null && p > 0 && !visited.contains(p))
                        .distinct()
                        .toList();
        while (!pending.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < pending.size(); i += 500) {
                List<Long> chunk = pending.subList(i, Math.min(i + 500, pending.size()));
                resourceMapper
                        .selectList(
                                new LambdaQueryWrapper<SysResource>()
                                        .in(SysResource::getId, chunk)
                                        .eq(SysResource::getStatus, 1))
                        .forEach(
                                row -> {
                                    if (resources.putIfAbsent(row.getId(), row) == null) {
                                        visited.add(row.getId());
                                        if (row.getParentId() != null
                                                && row.getParentId() > 0
                                                && !visited.contains(row.getParentId())) {
                                            next.add(row.getParentId());
                                        }
                                    }
                                });
            }
            pending = next.stream().filter(p -> !visited.contains(p)).distinct().toList();
        }
    }

    /**
     * 代际未变时回填资源树缓存并返回（避免覆盖更新后的新代际，对齐 gozero CacheResourcesAt）。
     */
    private UserResourcesResp cacheResult(long userId, long gen, UserResourcesResp resp) {
        if (rbacCache.generation(userId) == gen) {
            rbacCache.setResources(userId, gen, resp);
        }
        return resp;
    }

    /**
     * 资源节点递归组装（分组保留查询顺序）。
     */
    private ResourceNode toNode(SysResource row, Map<Long, List<SysResource>> byParent) {
        // 1. 扁平字段交给 MapStruct
        ResourceNode node = resourceConvert.toNode(row);
        // 2. 子节点递归挂载
        List<ResourceNode> children = new ArrayList<>();
        for (SysResource child : byParent.getOrDefault(row.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}
