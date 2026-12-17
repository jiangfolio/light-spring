package io.github.jiangbyte.light.portal.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;

import org.springframework.stereotype.Component;

/**
 * 当前登录用户端口实现。
 */
@Component
public class CurrentUserPort implements ICurrentUserPort {

    @Override
    public long userId() {
        return CurrentUser.userId();
    }
}
