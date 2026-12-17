package io.github.jiangbyte.light.portal.modular.auth.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.portal.modular.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.portal.modular.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.portal.modular.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.portal.modular.auth.model.CaptchaVerifier;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 门户邮箱验证码：登录发码（公开）、绑定发码与确认（需登录）。 当前无真实邮件通道，验证码以日志输出作为投递方式（演示环境约定）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthEmailService {

    /**
     * 邮箱登录验证码键前缀
     */
    private static final String OTP_LOGIN_KEY_PREFIX = LoginTypes.PORTAL + ":otp:login:";

    /**
     * 绑定邮箱验证码键前缀（键含用户与邮箱，防冒用他人验证码）
     */
    private static final String OTP_BIND_KEY_PREFIX = LoginTypes.PORTAL + ":otp:bind:";

    /**
     * 同一目标发码间隔限流键前缀
     */
    private static final String OTP_INTERVAL_KEY_PREFIX = LoginTypes.PORTAL + ":otp:interval:";

    /**
     * 验证码有效期
     */
    private static final Duration OTP_TTL = Duration.ofMinutes(5);

    /**
     * 同一目标发码最小间隔
     */
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);

    /**
     * 验证码位数
     */
    private static final int OTP_LENGTH = 6;

    /**
     * 绑定 OTP 单目标最大尝试次数（防暴力猜码，对齐 gozero MaxBindVerifyAttempts）
     */
    private static final int MAX_BIND_VERIFY_ATTEMPTS = 5;

    /**
     * 绑定 OTP 失败计数键前缀
     */
    private static final String OTP_ATTEMPT_KEY_PREFIX = LoginTypes.PORTAL + ":otp:attempt:";

    private final BizUserMapper bizUserMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final CaptchaVerifier captchaVerifier;

    /**
     * 发送邮箱登录验证码（公开接口；未绑定邮箱静默成功，避免账号枚举）。
     */
    public void sendLoginCode(SendEmailCodeParam req) {
        // 1. 图形验证码必校验（一次性，防刷）
        captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        // 2. 邮箱格式校验
        String email = requireEmail(req.getEmail());
        requireEmailChannel(req.getChannel());
        // 3. 同一邮箱发送间隔限流（默认 60 秒）
        requireSendInterval("login", email);
        // 4. 未绑定账号或非启用状态静默返回（不暴露邮箱是否注册，不发码）
        BizUser user =
                bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return;
        }
        // 5. 生成验证码并写入 Redis（5 分钟有效）
        String code = issueOtp(OTP_LOGIN_KEY_PREFIX + email);
        log.info("已发送邮箱登录验证码, email={}, code={}", email, code);
    }

    /**
     * 发送绑定邮箱验证码（需登录；邮箱被他人占用直接拒绝）。
     */
    public void sendBindCode(BindEmailSendParam req) {
        // 1. 图形验证码必校验
        captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        // 2. 邮箱格式校验
        String email = requireEmail(req.getEmail());
        requireEmailChannel(req.getChannel());
        // 3. 发码间隔限流
        requireSendInterval("bind", email);
        // 4. 邮箱占用检查：他人已绑定直接拒绝（自己重复绑定允许再次发码）
        long userId = SaTokenKits.PORTAL.getLoginIdAsLong();
        BizUser existing =
                bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
        if (existing != null && !existing.getId().equals(userId)) {
            throw BizException.badRequest("邮箱已被其他账号绑定");
        }
        // 5. 生成验证码（键绑定当前用户与邮箱，确认时校验归属）
        String code = issueOtp(OTP_BIND_KEY_PREFIX + userId + ":" + email);
        log.info("已发送绑定邮箱验证码, userId={}, email={}, code={}", userId, email, code);
    }

    /**
     * 确认绑定邮箱：一次性校验验证码后落库（唯一键兜底并发占用）。
     */
    public void confirmBind(BindEmailConfirmParam req) {
        // 1. 邮箱格式与验证码必填
        String email = requireEmail(req.getEmail());
        requireEmailChannel(req.getChannel());
        if (StrUtil.isBlank(req.getOtpCode())) {
            throw BizException.badRequest("邮箱验证码不能为空");
        }
        long userId = SaTokenKits.PORTAL.getLoginIdAsLong();
        // 2. 带尝试上限的一次性校验（键含当前用户与邮箱，防冒用；仅匹配才删）
        String otpKey = OTP_BIND_KEY_PREFIX + userId + ":" + email;
        if (!verifyCapped(otpKey, req.getOtpCode())) {
            throw BizException.badRequest("邮箱验证码错误或已过期");
        }
        // 3. 落库绑定（唯一键兜底：并发期被他人绑定则收敛为业务错误）
        BizUser upd = new BizUser();
        upd.setId(userId);
        upd.setEmail(email);
        upd.setUpdatedAt(LocalDateTime.now());
        try {
            bizUserMapper.updateById(upd);
        } catch (DuplicateKeyException ex) {
            throw BizException.badRequest("邮箱已被其他账号绑定");
        }
        log.info("绑定邮箱成功, userId={}, email={}", userId, email);
    }

    /**
     * 校验邮箱格式并规整（小写归一，避免大小写导致验证码键分裂）。
     */
    private String requireEmail(String raw) {
        String email = io.github.jiangbyte.light.common.otp.OtpUtil.normalizeEmail(raw);
        if (email.isEmpty()) {
            throw BizException.badRequest("邮箱不能为空");
        }
        if (!io.github.jiangbyte.light.common.otp.OtpUtil.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        return email;
    }

    /**
     * 带尝试上限的一次性校验：成功清零，失败累计，达上限后拒绝（对齐 gozero VerifyCapped）。
     */
    private boolean verifyCapped(String otpKey, String code) {
        if (StrUtil.isBlank(code)) {
            return false;
        }
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + otpKey;
        String raw = stringRedisTemplate.opsForValue().get(attemptKey);
        if (raw != null) {
            try {
                if (Long.parseLong(raw) >= MAX_BIND_VERIFY_ATTEMPTS) {
                    return false;
                }
            } catch (NumberFormatException ignored) {
                // 非法计数按未达上限处理
            }
        }
        if (io.github.jiangbyte.light.common.cache.RedisScripts.compareAndDelete(
                stringRedisTemplate, otpKey, code.trim(), true)) {
            stringRedisTemplate.delete(attemptKey);
            return true;
        }
        Long n = stringRedisTemplate.opsForValue().increment(attemptKey);
        if (n != null && n == 1L) {
            stringRedisTemplate.expire(attemptKey, OTP_TTL);
        }
        return false;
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

    /**
     * 同一场景同一邮箱的发码间隔限流。
     */
    private void requireSendInterval(String scene, String email) {
        // 1. SETNX + TTL 实现最小间隔；设置失败说明仍在间隔内
        Boolean first =
                stringRedisTemplate
                        .opsForValue()
                        .setIfAbsent(OTP_INTERVAL_KEY_PREFIX + scene + ":" + email, "1", SEND_INTERVAL);
        if (first == null || !first) {
            throw BizException.of(429, "发送过于频繁，请稍后再试");
        }
    }

    /**
     * 生成验证码并写入 Redis。
     */
    private String issueOtp(String key) {
        // 1. 生成 6 位数字验证码
        String code = RandomUtil.randomNumbers(OTP_LENGTH);
        // 2. 写入 Redis，5 分钟有效（覆盖重发）
        stringRedisTemplate.opsForValue().set(key, code, OTP_TTL);
        return code;
    }
}
