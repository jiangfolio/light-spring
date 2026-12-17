package io.github.jiangbyte.light.system.cases.auth.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditSupportPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICaptchaPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IOtpPort;
import io.github.jiangbyte.light.system.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.system.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.domain.auth.service.IAuthService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;

import java.time.Duration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 密码安全：修改密码与忘记密码重置。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthPasswordCase implements IAuthPasswordCase {

    /**
     * 找回密码重置令牌：对齐 gozero admin:otp:reset_password:email:token:。
     */
    private static final String RESET_KEY_PREFIX = "admin:otp:reset_password:email:token:";

    /**
     * 重置令牌 -> 目标的指针（用于重发时作废旧链接）。
     */
    private static final String RESET_BY_EMAIL_PREFIX =
            "admin:otp:reset_password:email:token_by_target:";

    /**
     * 重置令牌签发间隔（防刷）。
     */
    private static final String RESET_INTERVAL_PREFIX = "admin:otp:reset_password:email:interval:";

    private final IAuthRepository repository;
    private final IAuthService domainService;
    private final IPasswordPort passwordPort;
    private final ICurrentUserPort currentUser;
    private final ICaptchaPort captchaSupport;
    private final IOtpPort otpSupport;
    private final IAppConfigPort appConfig;
    private final IAuditSupportPort auditSupport;
    private final StringRedisTemplate redis;

    /**
     * 管理端前端根地址（重置邮件链接）
     */
    @Value("${light.frontend-base-url}")
    private String frontendBaseUrl;

    /**
     * 修改密码：校验旧密码、策略与历史，更新哈希并落历史。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void change(ChangePasswordParam req) {
        // 1. 解密并校验旧密码
        long userId = currentUser.userId();
        AuthUserEntity user = repository.findById(userId);
        if (user == null) {
            throw BizException.unauthorized("用户不存在");
        }
        String oldPlain = passwordPort.decrypt(req.getOldPassword());
        if (!domainService.passwordMatches(user, oldPlain)) {
            throw BizException.badRequest("当前密码不正确");
        }
        // 2. 校验新密码策略与历史防复用
        String newPlain = passwordPort.decrypt(req.getNewPassword());
        domainService.validatePolicy(newPlain);
        domainService.checkAndRecordPasswordHistory(userId, user.getPasswordHash(), newPlain);
        // 3. 更新哈希与改密时间，清除强制改密标记
        boolean updated =
                repository.updatePassword(
                        userId, user.getPasswordHash(), passwordPort.hash(newPlain), false, userId);
        if (!updated) {
            throw BizException.of(409, "密码已被并发修改，请重新登录后再试");
        }
        // 4. 改密后踢掉该账号全部会话（对齐 gozero，旧 token 立即失效）
        SaTokenKits.SYSTEM.logout(userId);
    }

    /**
     * 忘记密码-发送重置链接（公开）：不暴露邮箱是否注册。
     */
    @Override
    public void forgotSendCode(ForgotSendCodeParam req) {
        // 1. 校验图形验证码
        if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
            throw BizException.badRequest("验证码错误");
        }
        String email = otpSupport.normalizeEmail(req.getEmail());
        if (!otpSupport.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        // 2. 查绑定用户；不存在或停用静默成功，防枚举
        AuthUserEntity user = repository.findByEmail(email);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            log.info("忘记密码申请：邮箱未注册/停用 email={}", email);
            return;
        }
        // 3. 同一邮箱最小签发间隔（防刷，对齐 gozero IssueToken 间隔）
        long interval = Math.min(Math.max(appConfig.getInt("otp.send_interval_seconds", 60), 5), 3600);
        Boolean first =
                redis
                        .opsForValue()
                        .setIfAbsent(RESET_INTERVAL_PREFIX + email, "1", Duration.ofSeconds(interval));
        if (first == null || !first) {
            throw BizException.of(429, "发送过于频繁，请稍后再试");
        }
        // 4. 签发一次性重置令牌，并作废该邮箱旧令牌（对齐 gozero IssueToken）
        long ttl = Math.min(Math.max(appConfig.getInt("otp.email_ttl_seconds", 300), 60), 1800);
        String token = IdUtil.fastSimpleUUID();
        String old = redis.opsForValue().get(RESET_BY_EMAIL_PREFIX + email);
        if (StrUtil.isNotBlank(old)) {
            redis.delete(RESET_KEY_PREFIX + old);
        }
        redis.opsForValue().set(RESET_KEY_PREFIX + token, email, Duration.ofSeconds(ttl));
        redis.opsForValue().set(RESET_BY_EMAIL_PREFIX + email, token, Duration.ofSeconds(ttl));
        // 5. 邮件投递演示桩：真实环境替换为邮件服务调用
        log.info(
                "[EMAIL-STUB] 发送找回密码邮件 email={} reset_url={}/forgot-password?token={}",
                email,
                StrUtil.removeSuffix(frontendBaseUrl, "/"),
                token);
    }

    /**
     * 忘记密码-重置（公开）：令牌一次性原子消费（GETDEL）。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void forgotReset(ForgotResetParam req) {
        // 1. 原子消费令牌，值为绑定邮箱
        String token = StrUtil.trimToEmpty(req.getToken());
        String key = RESET_KEY_PREFIX + token;
        String email = redis.opsForValue().getAndDelete(key);
        if (StrUtil.isBlank(email)) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        // 2. 删除目标指针（若仍指向本令牌）
        String ptr = redis.opsForValue().get(RESET_BY_EMAIL_PREFIX + email);
        if (token.equals(ptr)) {
            redis.delete(RESET_BY_EMAIL_PREFIX + email);
        }
        // 3. 按邮箱定位用户；不存在或停用一律按链接失效处理
        AuthUserEntity user = repository.findByEmail(otpSupport.normalizeEmail(email));
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        long userId = user.getId();
        // 4. 校验新密码策略与历史防复用
        String newPlain = passwordPort.decrypt(req.getNewPassword());
        domainService.validatePolicy(newPlain);
        domainService.checkAndRecordPasswordHistory(userId, user.getPasswordHash(), newPlain);
        // 5. 更新密码并清除锁定与失败计数
        boolean updated =
                repository.updatePassword(
                        userId, user.getPasswordHash(), passwordPort.hash(newPlain), true, userId);
        if (!updated) {
            throw BizException.of(409, "密码已被并发修改，请重新发起找回");
        }
        // 6. 重置后吊销该用户全部会话
        SaTokenKits.SYSTEM.logout(userId);
        // 7. 写登录/操作审计（对齐 gozero forgot_reset）
        auditSupport.writeLoginLog(userId, user.getUsername(), "success", "找回密码重置成功");
        auditSupport.writeOperLog(
                userId,
                user.getUsername(),
                "auth",
                "forgot_reset",
                "POST",
                "/api/v1/auth/password/forgot/reset",
                "",
                0,
                "success",
                "找回密码重置成功");
    }

    /**
     * 通道校验：空值按 email，非 email 拒绝（对齐 gozero NormalizeChannel + 400）。
     */
    private void requireEmailChannel(String channel) {
        String ch = channel == null ? "" : channel.trim().toLowerCase(java.util.Locale.ROOT);
        if (!ch.isEmpty() && !"email".equals(ch)) {
            throw BizException.badRequest("暂不支持该发送通道");
        }
    }
}
