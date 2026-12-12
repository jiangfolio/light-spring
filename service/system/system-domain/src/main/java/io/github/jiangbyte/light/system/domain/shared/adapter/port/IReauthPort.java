package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 二次确认（敏感操作）端口。
 */
public interface IReauthPort {

    String TICKET_HEADER = "X-Reauth-Ticket";

    String issue(long userId);

    void require(long currentUserId);

    void validateIfPresent(long currentUserId);
}
