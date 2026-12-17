package io.github.jiangbyte.light.system.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;

import org.springframework.stereotype.Component;

/**
 * 当前登录用户端口实现：委托 Sa-Token Kit。
 */
@Component
public class CurrentUserPort implements ICurrentUserPort {

    @Override
    public long userId() {
        return CurrentUser.userId();
    }
}
