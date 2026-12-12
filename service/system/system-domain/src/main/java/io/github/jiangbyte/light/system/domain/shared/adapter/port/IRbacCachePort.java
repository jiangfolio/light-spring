package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import java.util.Collection;
import java.util.List;

/**
 * RBAC 权限缓存端口。
 */
public interface IRbacCachePort {

    long generation(long userId);

    void invalidate(long userId);

    void invalidateAfterCommit(long userId);

    void invalidateAll(Collection<Long> userIds);

    void invalidateUsersOfRole(long roleId);

    void invalidateUsersOfResource(long resourceId);

    List<String> getPerms(long userId, long generation);

    void setPerms(long userId, long generation, List<String> perms);

    <T> T getResources(long userId, long generation, Class<T> type);

    void setResources(long userId, long generation, Object payload);
}
