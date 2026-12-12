package io.github.jiangbyte.light.system.domain.auth.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.domain.auth.model.valobj.LoginStatus;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.types.exception.BizException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 认证领域服务实现：登录准入、密码策略/历史防复用、强制改密与认证代际。
 */
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private final IAuthRepository repository;
    private final IPasswordPort passwordPort;
    private final IAppConfigPort appConfig;

    @Override
    public LoginStatus checkLoginStatus(AuthUserEntity user) {
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return LoginStatus.DISABLED;
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            return LoginStatus.LOCKED;
        }
        return LoginStatus.ALLOWED;
    }

    @Override
    public boolean mustChangePassword(AuthUserEntity user) {
        boolean flagged = user.getMustChangePassword() != null && user.getMustChangePassword() == 1;
        return flagged || passwordExpired(user);
    }

    @Override
    public long authVersion(AuthUserEntity user) {
        return user.getAuthVersion() == null ? 0L : user.getAuthVersion();
    }

    @Override
    public boolean passwordMatches(AuthUserEntity user, String plain) {
        return passwordPort.matches(user.getPasswordHash(), plain);
    }

    @Override
    public void validatePolicy(String plain) {
        passwordPort.validatePolicy(plain);
    }

    @Override
    public void checkAndRecordPasswordHistory(long userId, String oldHash, String plain) {
        // 1. 候选哈希：当前密码 + 最近 N 条历史
        List<String> candidates = new ArrayList<>();
        if (StrUtil.isNotBlank(oldHash)) {
            candidates.add(oldHash);
        }
        int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
        if (historyCount > 0) {
            candidates.addAll(repository.recentPasswordHashes(userId, historyCount));
        }
        // 2. 逐条比对，命中即拒绝
        for (String candidate : candidates) {
            if (passwordPort.matches(candidate, plain)) {
                throw BizException.badRequest("不能复用近期使用过的密码");
            }
        }
        // 3. 落一条历史：记录被替换的「旧」哈希，无旧密码时不写
        if (historyCount > 0 && StrUtil.isNotBlank(oldHash)) {
            repository.savePasswordHistory(userId, oldHash);
            repository.trimPasswordHistory(userId, historyCount);
        }
    }

    /**
     * 密码是否过期（expire_days=0 表示不过期；从未改密视为已过期，对齐 gozero）。
     */
    private boolean passwordExpired(AuthUserEntity user) {
        int expireDays = appConfig.getInt("auth.password_expire_days", 90);
        if (expireDays <= 0) {
            return false;
        }
        if (user.getPasswordChangedAt() == null) {
            return true;
        }
        return user.getPasswordChangedAt().plusDays(expireDays).isBefore(LocalDateTime.now());
    }
}
