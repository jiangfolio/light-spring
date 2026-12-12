package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * admin 会话元数据存储端口。
 */
public interface IAdminSessionMetaStorePort {

    void put(
            String rawToken,
            long userId,
            String username,
            String nickname,
            String orgId,
            String ip,
            String userAgent,
            long loginAtEpochSec,
            long ttlSeconds);

    void delete(String rawToken);

    boolean isIdleExpiredAndTouch(String rawToken);
}
