package io.github.jiangbyte.light.system.infrastructure.adapter.port.session;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAdminSessionMetaStorePort;
import io.github.jiangbyte.light.system.infrastructure.support.AdminSessionMetaStore;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * admin 会话元数据端口实现。
 */
@Component
@RequiredArgsConstructor
public class AdminSessionMetaStorePort implements IAdminSessionMetaStorePort {

    private final AdminSessionMetaStore store;

    @Override
    public void put(
            String rawToken,
            long userId,
            String username,
            String nickname,
            String orgId,
            String ip,
            String userAgent,
            long loginAtEpochSec,
            long ttlSeconds) {
        store.put(rawToken, userId, username, nickname, orgId, ip, userAgent, loginAtEpochSec, ttlSeconds);
    }

    @Override
    public void delete(String rawToken) {
        store.delete(rawToken);
    }

    @Override
    public boolean isIdleExpiredAndTouch(String rawToken) {
        return store.isIdleExpiredAndTouch(rawToken);
    }
}
