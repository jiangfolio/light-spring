package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 在线会话登记簿端口。
 */
public interface ISessionRegistryPort {

    String REALM_ADMIN = "admin";
    String REALM_BIZ = "biz";

    void add(
            String realm,
            long userId,
            String username,
            String nickname,
            String ip,
            String userAgent,
            String rawToken,
            long loginAtEpochSec);

    void removeByToken(String realm, String rawToken);

    TokenEntry removeByHandle(String realm, String handle);

    List<TokenEntry> enforceMaxSessions(String realm, long userId, int max, String keepRawToken);

    List<TokenEntry> clearUser(String realm, long userId);

    List<TokenEntry> listOnline(String realm);

    long countOnline(String realm);

    OnlinePage pageOnlineUsers(String realm, long offset, long limit, String keyword);

    List<OnlineAgg> aggregateOnlineUsers(String realm);

    long issuedTotal(String realm);

    long issuedSince(String realm, long sinceEpochSec);

    LocalDateTime formatLoginAt(long epochSec);

    String maskToken(String rawToken);

    record OnlineAgg(
            long userId, String username, String nickname, String ip, long loginAt, int tokenCount) {}

    record OnlinePage(List<OnlineAgg> items, long total) {}

    record TokenEntry(
            String handle,
            String token,
            long userId,
            String username,
            String nickname,
            String ip,
            String userAgent,
            long loginAt) {}
}
