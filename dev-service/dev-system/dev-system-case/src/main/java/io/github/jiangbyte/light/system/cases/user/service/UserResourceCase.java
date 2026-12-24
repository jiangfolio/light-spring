package io.github.jiangbyte.light.system.cases.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.api.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.api.user.result.UserResourcesResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.TreeUtil;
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
import io.github.jiangbyte.light.system.domain.resource.enums.ResourceType;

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
        // 1. 确定目标用户；仅允许查询本人
        long current = currentUser.userId();
        long userId = query.getUserId() == null ? current : query.getUserId();
        domainService.assertSelfOnlyResourceQuery(current, userId);
        // 1.1 资源树缓存（按用户代际）：命中即返回
        long gen = rbacCache.generation(userId);
        UserResourcesResult cached = rbacCache.getResources(userId, gen, UserResourcesResult.class);
        if (cached != null) {
            return cached;
        }
        // 2. 取用户「启用」角色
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
        // 6. 补齐启用祖先，避免孤儿抬根破坏菜单树
        List<ResourceEntity> resources = repository.findEnabledResourcesWithAncestors(resourceIds);
        // 7. 按 sort/id 重排后组装树
        Set<Long> present =
                resources.stream()
                        .map(ResourceEntity::getId)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        List<ResourceNodeResult> nodes =
                resources.stream()
                        .map(
                                row -> {
                                    ResourceNodeResult node =
                                            BeanUtil.toBean(row, ResourceNodeResult.class);
                                    node.setPermCode(
                                            StrUtil.blankToDefault(row.getPermCode(), ""));
                                    if (row.getParentId() != 0
                                            && !present.contains(row.getParentId())) {
                                        node.setParentId(0L);
                                    }
                                    return node;
                                })
                        .toList();
        resp.setResources(
                TreeUtil.build(
                        nodes,
                        0L,
                        ResourceNodeResult::getId,
                        ResourceNodeResult::getParentId,
                        ResourceNodeResult::setChildren));
        // 8. 权限码 = 绑定资源中「按钮类型且启用」的 perm_code
        resp.setPerms(
                bound.stream()
                        .filter(
                                r ->
                                        ResourceType.BUTTON.matches(r.getType())
                                                && r.getStatus() != null
                                                && r.getStatus() == 1)
                        .map(ResourceEntity::getPermCode)
                        .filter(StrUtil::isNotBlank)
                        .distinct()
                        .toList());
        return cacheResult(userId, gen, resp);
    }

    /**
     * 代际未变时回填资源树缓存并返回。
     */
    private UserResourcesResult cacheResult(long userId, long gen, UserResourcesResult resp) {
        if (rbacCache.generation(userId) == gen) {
            rbacCache.setResources(userId, gen, resp);
        }
        return resp;
    }

}
