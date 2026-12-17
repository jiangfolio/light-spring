package io.github.jiangbyte.light.system.modular.auth.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.core.support.AppConfigSupport;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.core.support.CaptchaSupport;
import io.github.jiangbyte.light.system.core.support.OtpSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import io.github.jiangbyte.light.system.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.time.Duration;
import java.time.LocalDateTime;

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
public class AuthPasswordService {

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

    private final SysUserMapper userMapper;
    private final Sm2PasswordCipher pwdCipher;
    private final PasswordSupport passwordSupport;
    private final CaptchaSupport captchaSupport;
    private final AppConfigSupport appConfig;
    private final AuditSupport auditSupport;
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
    public void change(ChangePasswordParam req) {
        // 1. 解密并校验旧密码
        long userId = CurrentUser.userId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.unauthorized("用户不存在");
        }
        String oldPlain = pwdCipher.decryptPassword(req.getOldPassword());
        if (!passwordSupport.matches(user.getPasswordHash(), oldPlain)) {
            throw BizException.badRequest("当前密码不正确");
        }
        // 2. 校验新密码策略与历史防复用
        String newPlain = pwdCipher.decryptPassword(req.getNewPassword());
        passwordSupport.validatePolicy(newPlain);
        passwordSupport.checkSysHistoryAndSave(userId, user.getPasswordHash(), newPlain);
        // 3. 更新哈希与改密时间，清除强制改密标记；ORM 写入下一认证代际
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .eq(SysUser::getPasswordHash, user.getPasswordHash())
                        .set(SysUser::getAuthVersion, nextAuthVersion(user.getAuthVersion()))
                        .set(SysUser::getPasswordHash, passwordSupport.hash(newPlain))
                        .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
                        .set(SysUser::getMustChangePassword, 0)
                        .set(SysUser::getUpdatedBy, userId);
        int rows = userMapper.update(null, update);
        if (rows == 0) {
            throw BizException.of(409, "密码已被并发修改，请重新登录后再试");
        }
        // 4. 改密后踢掉该账号全部会话（对齐 gozero，旧 token 立即失效）
        SaTokenKits.SYSTEM.logout(userId);
    }

    /**
     * 忘记密码-发送重置链接（公开）：不暴露邮箱是否注册。
     */
    public void forgotSendCode(ForgotSendCodeParam req) {
        // 1. 校验图形验证码
        if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
            throw BizException.badRequest("验证码错误");
        }
        String email = OtpSupport.normalizeEmail(req.getEmail());
        if (!OtpSupport.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        // 2. 查绑定用户；不存在或停用静默成功，防枚举
        SysUser user =
                userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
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
        SysUser user =
                userMapper.selectOne(
                        new LambdaQueryWrapper<SysUser>()
                                .eq(SysUser::getEmail, OtpSupport.normalizeEmail(email)));
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        long userId = user.getId();
        // 3. 校验新密码策略与历史防复用
        String newPlain = pwdCipher.decryptPassword(req.getNewPassword());
        passwordSupport.validatePolicy(newPlain);
        passwordSupport.checkSysHistoryAndSave(userId, user.getPasswordHash(), newPlain);
        // 4. 更新密码并清除锁定与失败计数；ORM 写入下一认证代际
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .eq(SysUser::getPasswordHash, user.getPasswordHash())
                        .set(SysUser::getAuthVersion, nextAuthVersion(user.getAuthVersion()))
                        .set(SysUser::getPasswordHash, passwordSupport.hash(newPlain))
                        .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
                        .set(SysUser::getMustChangePassword, 0)
                        .set(SysUser::getFailCount, 0)
                        .set(SysUser::getLockedUntil, null)
                        .set(SysUser::getUpdatedBy, userId);
        int rows = userMapper.update(null, update);
        if (rows == 0) {
            throw BizException.of(409, "密码已被并发修改，请重新发起找回");
        }
        // 5. 重置后吊销该用户全部会话
        SaTokenKits.SYSTEM.logout(userId);
        // 6. 写登录/操作审计（对齐 gozero forgot_reset）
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

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
