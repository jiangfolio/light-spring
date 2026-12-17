package io.github.jiangbyte.light.portal.cases.auth.service;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.portal.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.portal.cases.config.PortalConfig;
import io.github.jiangbyte.light.portal.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.service.IAuthService;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.portal.domain.auth.adapter.port.ICaptchaVerifierPort;
import io.github.jiangbyte.light.types.exception.BizException;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 门户密码：修改（需登录）、忘记密码发链接（公开）、凭一次性令牌重置（公开）。 当前无真实邮件通道，重置链接以日志输出作为投递方式（演示环境约定）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthPasswordCase implements IAuthPasswordCase {

    /**
     * 忘记密码重置令牌 Redis 键前缀
     */
    private static final String FORGOT_TOKEN_KEY_PREFIX = "portal:forgot:token:";

    /**
     * 重置令牌 -> 用户 的指针（用于重发时作废旧链接）
     */
    private static final String FORGOT_BY_USER_KEY_PREFIX = "portal:forgot:token_by_user:";

    /**
     * 发码间隔限流键前缀
     */
    private static final String FORGOT_INTERVAL_KEY_PREFIX = "portal:forgot:interval:";

    /**
     * 同一邮箱发送间隔
     */
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);

    private final IAuthRepository repository;
    private final IAuthService domainService;
    private final IPasswordPort passwordPort;
    private final ICurrentUserPort currentUser;
    private final IAuditPort auditPort;
    private final IAppConfigPort appConfig;
    private final ICaptchaVerifierPort captchaVerifier;
    private final StringRedisTemplate stringRedisTemplate;
    private final PortalConfig.AppProperties appProperties;

    /**
     * 修改密码：校验原密码 + 新密码策略 + 历史不复用，成功后全端强退。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void change(ChangePasswordParam req) {
        // 1. 解密新旧密码（SM2）
        String oldPlain = passwordPort.decrypt(req.getOldPassword());
        String newPlain = passwordPort.decrypt(req.getNewPassword());
        // 2. 当前用户必须存在
        long userId = currentUser.userId();
        AuthUserEntity user =
                repository
                        .findById(userId)
                        .orElseThrow(() -> BizException.unauthorized("未登录或登录已失效"));
        // 3. 校验原密码
        if (!domainService.passwordMatches(user, oldPlain)) {
            throw BizException.badRequest("原密码错误");
        }
        // 4. 新密码策略校验，且不能与原密码相同
        domainService.validatePolicy(newPlain);
        if (domainService.passwordMatches(user, newPlain)) {
            throw BizException.badRequest("新密码不能与原密码相同");
        }
        // 5. 新密码不能与近期历史密码重复
        domainService.rejectReusedPassword(userId, newPlain);
        // 6. 条件更新密码与安全字段（清失败计数 / 锁定 / 强制改密标记）
        applyNewPassword(userId, user.getPasswordHash(), passwordPort.hash(newPlain));
        // 7. 改密后全端强退（前端引导重新登录）
        SaTokenKits.PORTAL.logout(userId);
        auditPort.setSummary("修改密码");
        log.info("门户用户修改密码成功, userId={}", userId);
    }

    /**
     * 忘记密码-发送重置链接（公开；未绑定邮箱静默成功，避免账号枚举）。
     */
    @Override
    public void forgotSendCode(ForgotSendCodeParam req) {
        // 1. 图形验证码必校验（一次性，防刷）
        captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        // 2. 邮箱格式校验（小写归一）
        String email = StrUtil.trimToEmpty(req.getEmail()).toLowerCase(java.util.Locale.ROOT);
        if (StrUtil.isBlank(email) || !Validator.isEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        // 3. 同一邮箱发送间隔限流
        Boolean first =
                stringRedisTemplate
                        .opsForValue()
                        .setIfAbsent(FORGOT_INTERVAL_KEY_PREFIX + email, "1", SEND_INTERVAL);
        if (first == null || !first) {
            throw BizException.of(429, "发送过于频繁，请稍后再试");
        }
        // 4. 未绑定/停用账号静默返回（不暴露邮箱是否注册）
        AuthUserEntity user = repository.findByEmail(email).orElse(null);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return;
        }
        // 5. 生成一次性重置令牌（有效期取 otp.email_ttl_seconds，默认 300s），作废该用户旧链接
        long ttlSec =
                Math.min(Math.max(appConfig.getInt("otp.email_ttl_seconds", 300), 60), 1800);
        Duration ttl = Duration.ofSeconds(ttlSec);
        String token = IdUtil.fastSimpleUUID();
        String old = stringRedisTemplate.opsForValue().get(FORGOT_BY_USER_KEY_PREFIX + user.getId());
        if (StrUtil.isNotBlank(old)) {
            stringRedisTemplate.delete(FORGOT_TOKEN_KEY_PREFIX + old);
        }
        stringRedisTemplate
                .opsForValue()
                .set(FORGOT_TOKEN_KEY_PREFIX + token, String.valueOf(user.getId()), ttl);
        stringRedisTemplate.opsForValue().set(FORGOT_BY_USER_KEY_PREFIX + user.getId(), token, ttl);
        String resetUrl =
                StrUtil.removeSuffix(appProperties.getFrontendBaseUrl(), "/")
                        + "/forgot-password?token="
                        + token;
        log.info("已发送找回密码重置链接, userId={}, email={}, url={}", user.getId(), email, resetUrl);
    }

    /**
     * 忘记密码-凭令牌重置：一次性消费令牌，校验策略与历史后落库并全端强退。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotReset(ForgotResetParam req) {
        // 1. 令牌必填并一次性消费
        String token = StrUtil.trimToEmpty(req.getToken());
        if (StrUtil.isBlank(token)) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        String tokenKey = FORGOT_TOKEN_KEY_PREFIX + token;
        String userIdRaw = stringRedisTemplate.opsForValue().get(tokenKey);
        stringRedisTemplate.delete(tokenKey);
        if (StrUtil.isBlank(userIdRaw)) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        // 2. 删除目标指针（若仍指向本令牌）
        long userId = Long.parseLong(userIdRaw);
        String ptr = stringRedisTemplate.opsForValue().get(FORGOT_BY_USER_KEY_PREFIX + userId);
        if (token.equals(ptr)) {
            stringRedisTemplate.delete(FORGOT_BY_USER_KEY_PREFIX + userId);
        }
        // 3. 用户必须仍存在且启用（对齐 gozero Status != 1）
        AuthUserEntity user = repository.findById(userId).orElse(null);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        // 4. 新密码策略校验 + 历史不复用
        String newPlain = passwordPort.decrypt(req.getNewPassword());
        domainService.validatePolicy(newPlain);
        domainService.rejectReusedPassword(userId, newPlain);
        // 5. 落库新密码并全端强退
        applyNewPassword(userId, user.getPasswordHash(), passwordPort.hash(newPlain));
        SaTokenKits.PORTAL.logout(userId);
        auditPort.setSummary("重置密码");
        log.info("门户用户重置密码成功, userId={}", userId);
    }

    /**
     * 条件更新新密码并记录被替换的旧密码历史（清空锁定与失败计数、强制改密标记）。
     */
    private void applyNewPassword(long userId, String oldHash, String newHash) {
        // 1. 主键条件更新目标列，显式清空锁定与计数
        LocalDateTime now = LocalDateTime.now();
        boolean updated = repository.updatePassword(userId, oldHash, newHash, now);
        if (!updated) {
            throw BizException.of(409, "密码已被并发修改，请重新操作");
        }
        // 2. 记录被替换的「旧」密码哈希（对齐 gozero PasswordHash: oldHash），供后续复用校验
        domainService.recordPasswordHistory(userId, oldHash);
    }
}
