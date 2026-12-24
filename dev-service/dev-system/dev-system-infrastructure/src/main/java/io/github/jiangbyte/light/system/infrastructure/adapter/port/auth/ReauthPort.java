package io.github.jiangbyte.light.system.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.system.infrastructure.support.ReauthSupport;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 二次确认端口实现。
 */
@Component
@RequiredArgsConstructor
public class ReauthPort implements IReauthPort {

    private final ReauthSupport support;

    @Override
    public String issue(long userId) {
        return support.issue(userId);
    }

    @Override
    public void require(long currentUserId) {
        support.require(currentUserId);
    }

    @Override
    public void validateIfPresent(long currentUserId) {
        support.validateIfPresent(currentUserId);
    }
}
