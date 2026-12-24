package io.github.jiangbyte.light.system.infrastructure.adapter.port.session;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.ISessionRegistryPort;
import io.github.jiangbyte.light.system.infrastructure.support.SessionRegistry;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 在线会话登记簿端口实现：记录类型与支撑实现间转换。
 */
@Component
@RequiredArgsConstructor
public class SessionRegistryPort implements ISessionRegistryPort {

    private final SessionRegistry registry;

    @Override
    public void add(
            String realm,
            long userId,
            String username,
            String nickname,
            String ip,
            String userAgent,
            String rawToken,
            long loginAtEpochSec) {
        registry.add(realm, userId, username, nickname, ip, userAgent, rawToken, loginAtEpochSec);
    }

    @Override
    public void removeByToken(String realm, String rawToken) {
        registry.removeByToken(realm, rawToken);
    }

    @Override
    public TokenEntry removeByHandle(String realm, String handle) {
        return toDomain(registry.removeByHandle(realm, handle));
    }

    @Override
    public List<TokenEntry> enforceMaxSessions(String realm, long userId, int max, String keepRawToken) {
        return registry.enforceMaxSessions(realm, userId, max, keepRawToken).stream()
                .map(SessionRegistryPort::toDomain)
                .toList();
    }

    @Override
    public List<TokenEntry> clearUser(String realm, long userId) {
        return registry.clearUser(realm, userId).stream().map(SessionRegistryPort::toDomain).toList();
    }

    @Override
    public List<TokenEntry> listOnline(String realm) {
        return registry.listOnline(realm).stream().map(SessionRegistryPort::toDomain).toList();
    }

    @Override
    public long countOnline(String realm) {
        return registry.countOnline(realm);
    }

    @Override
    public OnlinePage pageOnlineUsers(String realm, long offset, long limit, String keyword) {
        SessionRegistry.OnlinePage p = registry.pageOnlineUsers(realm, offset, limit, keyword);
        return new OnlinePage(p.items().stream().map(SessionRegistryPort::toDomain).toList(), p.total());
    }

    @Override
    public List<OnlineAgg> aggregateOnlineUsers(String realm) {
        return registry.aggregateOnlineUsers(realm).stream()
                .map(SessionRegistryPort::toDomain)
                .toList();
    }

    @Override
    public long issuedTotal(String realm) {
        return registry.issuedTotal(realm);
    }

    @Override
    public long issuedSince(String realm, long sinceEpochSec) {
        return registry.issuedSince(realm, sinceEpochSec);
    }

    @Override
    public LocalDateTime formatLoginAt(long epochSec) {
        return SessionRegistry.formatLoginAt(epochSec);
    }

    @Override
    public String maskToken(String rawToken) {
        return SessionRegistry.maskToken(rawToken);
    }

    private static TokenEntry toDomain(SessionRegistry.TokenEntry e) {
        return e == null
                ? null
                : new TokenEntry(
                        e.handle(),
                        e.token(),
                        e.userId(),
                        e.username(),
                        e.nickname(),
                        e.ip(),
                        e.userAgent(),
                        e.loginAt());
    }

    private static OnlineAgg toDomain(SessionRegistry.OnlineAgg a) {
        return new OnlineAgg(
                a.userId(), a.username(), a.nickname(), a.ip(), a.loginAt(), a.tokenCount());
    }
}
