package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * 用户 RBAC 权限 / 资源缓存。
 *
 * <p>以「用户代际」为版本：角色/资源/授权变更时 INCR 该用户代际，旧代际键自然不可读、按 TTL 过期；读侧命中即返回，未命中回源 DB 并仅在代际未变时回填，避免覆盖更新后的新代际。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RbacCache {

    private static final String GEN_KEY = "app:rbac:user:gen:";
    private static final String PERMS_KEY = "app:rbac:user:perms:";
    private static final String RES_KEY = "app:rbac:user:resources:";
    private static final long TTL_SECONDS = 1800;

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final RelRoleResourceMapper roleResourceMapper;

    /**
     * 当前用户代际；Redis 异常按 0 处理（等价无缓存）。
     */
    public long generation(long userId) {
        try {
            String val = redis.opsForValue().get(GEN_KEY + userId);
            return StrUtil.isBlank(val) ? 0L : Long.parseLong(val.trim());
        } catch (Exception ex) {
            log.warn("读取 RBAC 代际失败 user={}: {}", userId, ex.getMessage());
            return 0L;
        }
    }

    /**
     * 推进用户代际，使旧代际缓存不可读。
     */
    public void invalidate(long userId) {
        if (userId <= 0) {
            return;
        }
        try {
            redis.opsForValue().increment(GEN_KEY + userId);
        } catch (Exception ex) {
            log.warn("失效 RBAC 缓存失败 user={}: {}", userId, ex.getMessage());
        }
    }

    /**
     * 事务提交后失效单个用户缓存（避免事务内失效导致并发回填旧数据）。
     */
    public void invalidateAfterCommit(long userId) {
        runAfterCommit(() -> invalidate(userId));
    }

    public void invalidateAll(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        List<Long> copy = new ArrayList<>(userIds);
        runAfterCommit(
                () -> {
                    for (Long id : copy) {
                        if (id != null) {
                            invalidate(id);
                        }
                    }
                });
    }

    /**
     * 失效某角色全部持有人的缓存（角色-资源或角色范围变更后，事务提交后执行）。
     */
    public void invalidateUsersOfRole(long roleId) {
        invalidateAll(userIdsOfRole(roleId));
    }

    /**
     * 失效绑定某资源的全部角色持有人缓存（资源权限码变更/删除后，事务提交后执行）。
     */
    public void invalidateUsersOfResource(long resourceId) {
        List<Long> roleIds =
                roleResourceMapper
                        .selectList(
                                new LambdaQueryWrapper<RelRoleResource>()
                                        .select(RelRoleResource::getRoleId)
                                        .eq(RelRoleResource::getResourceId, resourceId))
                        .stream()
                        .map(RelRoleResource::getRoleId)
                        .distinct()
                        .toList();
        if (roleIds.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        SafeIn.query(
                        roleIds,
                        chunk ->
                                userRoleMapper.selectList(
                                        new LambdaQueryWrapper<RelUserRole>()
                                                .select(RelUserRole::getUserId)
                                                .in(RelUserRole::getRoleId, chunk)))
                .forEach(row -> userIds.add(row.getUserId()));
        invalidateAll(userIds);
    }

    /**
     * 事务同步生效时注册 afterCommit 回调，否则立即执行。
     */
    private void runAfterCommit(Runnable action) {
        try {
            if (org.springframework.transaction.support.TransactionSynchronizationManager
                    .isSynchronizationActive()) {
                org.springframework.transaction.support.TransactionSynchronizationManager
                        .registerSynchronization(
                                new org.springframework.transaction.support.TransactionSynchronization() {
                                    @Override
                                    public void afterCommit() {
                                        action.run();
                                    }
                                });
                return;
            }
        } catch (Exception ex) {
            log.warn("注册事务后失效回调失败，立即失效: {}", ex.getMessage());
        }
        action.run();
    }

    /**
     * 读取权限码缓存；未命中返回 null。
     */
    public List<String> getPerms(long userId, long generation) {
        try {
            String val = redis.opsForValue().get(PERMS_KEY + userId + ":" + generation);
            if (StrUtil.isBlank(val)) {
                return null;
            }
            return objectMapper.readValue(val, new TypeReference<List<String>>() {
            });
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 回填权限码缓存。
     */
    public void setPerms(long userId, long generation, List<String> perms) {
        try {
            redis
                    .opsForValue()
                    .set(
                            PERMS_KEY + userId + ":" + generation,
                            objectMapper.writeValueAsString(perms),
                            Duration.ofSeconds(TTL_SECONDS));
        } catch (Exception ex) {
            log.warn("回填 RBAC 权限缓存失败 user={}: {}", userId, ex.getMessage());
        }
    }

    /**
     * 读取资源树缓存；未命中返回 null。
     */
    public <T> T getResources(long userId, long generation, Class<T> type) {
        try {
            String val = redis.opsForValue().get(RES_KEY + userId + ":" + generation);
            if (StrUtil.isBlank(val)) {
                return null;
            }
            return objectMapper.readValue(val, type);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 回填资源树缓存。
     */
    public void setResources(long userId, long generation, Object payload) {
        try {
            redis
                    .opsForValue()
                    .set(
                            RES_KEY + userId + ":" + generation,
                            objectMapper.writeValueAsString(payload),
                            Duration.ofSeconds(TTL_SECONDS));
        } catch (Exception ex) {
            log.warn("回填 RBAC 资源缓存失败 user={}: {}", userId, ex.getMessage());
        }
    }

    private List<Long> userIdsOfRole(long roleId) {
        return new ArrayList<>(
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getUserId)
                                        .eq(RelUserRole::getRoleId, roleId))
                        .stream()
                        .map(RelUserRole::getUserId)
                        .distinct()
                        .toList());
    }
}
