package io.github.jiangbyte.light.portal.domain.auth.service;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.portal.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.valobj.LoginStatus;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.types.exception.BizException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 认证领域服务实现（纯规则，持久化/密码能力经端口注入）。
 */
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    /**
     * 用户名规则：3~32 位字母数字下划线（与前端 validateUsername 一致）。
     */
    private static final Pattern USERNAME_RE = Pattern.compile("^[a-zA-Z0-9_]{3,32}$");

    /**
     * 昵称长度上限（表字段 VARCHAR(64)）。
     */
    private static final int NICKNAME_MAX = 64;

    /**
     * 密码历史复用条数配置键。
     */
    private static final String KEY_HISTORY_COUNT = "auth.password_history_count";

    /**
     * 密码历史复用条数默认值。
     */
    private static final int DEFAULT_HISTORY_COUNT = 5;

    /**
     * 密码历史复用条数上限（防配置异常拖垮校验）。
     */
    private static final int MAX_HISTORY_COUNT = 10;

    private final IAuthRepository repository;
    private final IPasswordPort passwordPort;
    private final IAppConfigPort appConfig;

    @Override
    public LoginStatus checkLoginStatus(AuthUserEntity user) {
        // 1. 仅 status==1 视为启用，其余（停用/其它异常值/null）一律拒绝
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return LoginStatus.DISABLED;
        }
        // 2. 锁定期内拒绝
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            return LoginStatus.LOCKED;
        }
        return LoginStatus.ALLOWED;
    }

    @Override
    public boolean mustChangePassword(AuthUserEntity user) {
        return user.getMustChangePassword() != null && user.getMustChangePassword() == 1;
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
    public void rejectReusedPassword(long userId, String plain) {
        // 1. 读取复用条数配置（默认 5，上限 10）
        int count = readHistoryCount();
        // 2. 拉取最近 N 条历史哈希，逐一比对命中即拒绝
        List<String> hashes = repository.recentPasswordHashes(userId, count);
        for (String hash : hashes) {
            if (passwordPort.matches(hash, plain)) {
                throw BizException.badRequest("新密码不能与最近使用过的密码相同");
            }
        }
    }

    @Override
    public void recordPasswordHistory(long userId, String oldHash) {
        // 1. 无旧密码或未启用历史时跳过
        int count = readHistoryCount();
        if (count <= 0 || StrUtil.isBlank(oldHash)) {
            return;
        }
        // 2. 记录被替换的「旧」密码哈希，并裁剪为最近 N 条
        repository.savePasswordHistory(userId, oldHash, LocalDateTime.now());
        repository.trimPasswordHistory(userId, count);
    }

    @Override
    public String requireUsername(String rawUsername) {
        String username = StrUtil.trimToEmpty(rawUsername);
        if (!USERNAME_RE.matcher(username).matches()) {
            throw BizException.badRequest("用户名须为 3~32 位字母、数字或下划线");
        }
        return username;
    }

    @Override
    public String requireNickname(String rawNickname, String username) {
        String nickname = StrUtil.trimToEmpty(rawNickname);
        if (nickname.length() > NICKNAME_MAX) {
            throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX + " 个字符");
        }
        return StrUtil.isBlank(nickname) ? username : nickname;
    }

    @Override
    public String normalizeRegistrationEmail(String rawEmail) {
        String email = StrUtil.trimToEmpty(rawEmail).toLowerCase(Locale.ROOT);
        if (StrUtil.isBlank(email)) {
            return null;
        }
        if (!Validator.isEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        return email;
    }

    @Override
    public void requireUsernameFree(String username) {
        if (repository.findByUsername(username).isPresent()) {
            throw BizException.badRequest("用户名已存在");
        }
    }

    @Override
    public void rejectEmailOccupied(String email, Long excludeUserId) {
        repository
                .findByEmail(email)
                .ifPresent(
                        existing -> {
                            if (excludeUserId == null
                                    || !existing.getId().equals(excludeUserId)) {
                                throw BizException.badRequest("邮箱已被其他账号绑定");
                            }
                        });
    }

    /**
     * 读取历史复用条数配置并夹取到合法区间。
     */
    private int readHistoryCount() {
        // 1. 读取 auth.password_history_count（缺省 5）
        int count = appConfig.getInt(KEY_HISTORY_COUNT, DEFAULT_HISTORY_COUNT);
        // 2. 非法值回落默认并限制上限，避免配置异常拖垮校验
        if (count <= 0) {
            count = DEFAULT_HISTORY_COUNT;
        }
        return Math.min(count, MAX_HISTORY_COUNT);
    }
}
