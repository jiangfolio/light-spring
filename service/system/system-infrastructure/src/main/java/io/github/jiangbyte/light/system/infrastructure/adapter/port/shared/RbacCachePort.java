package io.github.jiangbyte.light.system.infrastructure.adapter.port.shared;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;
import io.github.jiangbyte.light.system.infrastructure.support.RbacCache;

import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * RBAC 权限缓存端口实现。
 */
@Component
@RequiredArgsConstructor
public class RbacCachePort implements IRbacCachePort {

    private final RbacCache cache;

    @Override
    public long generation(long userId) {
        return cache.generation(userId);
    }

    @Override
    public void invalidate(long userId) {
        cache.invalidate(userId);
    }

    @Override
    public void invalidateAfterCommit(long userId) {
        cache.invalidateAfterCommit(userId);
    }

    @Override
    public void invalidateAll(Collection<Long> userIds) {
        cache.invalidateAll(userIds);
    }

    @Override
    public void invalidateUsersOfRole(long roleId) {
        cache.invalidateUsersOfRole(roleId);
    }

    @Override
    public void invalidateUsersOfResource(long resourceId) {
        cache.invalidateUsersOfResource(resourceId);
    }

    @Override
    public List<String> getPerms(long userId, long generation) {
        return cache.getPerms(userId, generation);
    }

    @Override
    public void setPerms(long userId, long generation, List<String> perms) {
        cache.setPerms(userId, generation, perms);
    }

    @Override
    public <T> T getResources(long userId, long generation, Class<T> type) {
        return cache.getResources(userId, generation, type);
    }

    @Override
    public void setResources(long userId, long generation, Object payload) {
        cache.setResources(userId, generation, payload);
    }
}
