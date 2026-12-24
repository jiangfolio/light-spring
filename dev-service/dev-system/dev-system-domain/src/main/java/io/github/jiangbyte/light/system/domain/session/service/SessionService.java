package io.github.jiangbyte.light.system.domain.session.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.session.adapter.repository.ISessionRepository;
import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;
import io.github.jiangbyte.light.shared.core.exception.BizException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.jiangbyte.light.system.domain.session.enums.SessionRealm;

/**
 * 会话管理领域服务实现：端侧枚举、强退保护与目标用户存在性规则。
 */
@Service
@RequiredArgsConstructor
public class SessionService implements ISessionService {

    /** 内置账号 ID，禁止强退。 */
    private static final long BUILT_IN_USER_ID = 1L;

    private final ISessionRepository repository;

    @Override
    public String requireRealm(String raw) {
        String realm = StrUtil.trimToEmpty(raw);
        if (!SessionRealm.ADMIN.code().equals(realm) && !SessionRealm.PORTAL.code().equals(realm)) {
            throw BizException.badRequest("realm 仅支持 admin 或 portal");
        }
        return realm;
    }

    @Override
    public boolean isAdminRealm(String realm) {
        return SessionRealm.ADMIN.code().equals(realm);
    }

    @Override
    public boolean isPortalRealm(String realm) {
        return SessionRealm.PORTAL.code().equals(realm);
    }

    @Override
    public boolean requiresPortalPermission(String realm) {
        return SessionRealm.PORTAL.code().equals(realm);
    }

    @Override
    public void assertKickable(long operatorUserId, long targetUserId) {
        if (targetUserId == BUILT_IN_USER_ID || targetUserId == operatorUserId) {
            throw BizException.badRequest("内置账号与当前登录会话不允许强退");
        }
    }

    @Override
    public SessionUserEntity requireTargetUser(long userId) {
        SessionUserEntity target = repository.findById(userId);
        if (target == null) {
            throw BizException.of(404, "用户不存在");
        }
        return target;
    }
}
