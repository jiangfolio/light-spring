package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.security.otp.OtpUtil;

import java.time.Duration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 邮箱验证码（OTP）：Redis 存储 + 发送节流；邮件投递为演示桩（记日志）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OtpSupport {

    /**
     * OTP 使用场景（对齐 gozero otp.Scene*）。
     */
    public static final String SCENE_LOGIN = "login";

    public static final String SCENE_BIND = "bind_email";

    /**
     * 绑定邮箱 OTP 单目标最大尝试次数（防暴力猜码，对齐 gozero MaxBindVerifyAttempts）。
     */
    public static final int MAX_BIND_VERIFY_ATTEMPTS = 5;

    private static final String CODE_PREFIX = "light:otp:code:";
    private static final String SEND_AT_PREFIX = "light:otp:sendat:";
    private static final String ATTEMPT_PREFIX = "light:otp:attempt:";

    private final StringRedisTemplate redis;
    private final AppConfigSupport appConfig;

    /**
     * 归一化邮箱：去空白、转小写（委托 common OtpUtil）。
     */
    public static String normalizeEmail(String raw) {
        return OtpUtil.normalizeEmail(raw);
    }

    /**
     * 校验邮箱格式（委托 common OtpUtil，对齐 gozero ValidEmail）。
     */
    public static boolean validEmail(String email) {
        return OtpUtil.validEmail(email);
    }

    /**
     * 发送验证码：原子节流校验 → 生成 → 落 Redis → 投递（桩）。
     */
    public void send(String scene, String email) {
        // 1. 读取配置
        int length = Math.min(Math.max(appConfig.getInt("otp.email_length", 6), 4), 8);
        long ttl = Math.min(Math.max(appConfig.getInt("otp.email_ttl_seconds", 300), 60), 1800);
        long interval = Math.min(Math.max(appConfig.getInt("otp.send_interval_seconds", 60), 5), 3600);
        // 2. 原子占用发送间隔（SETNX）：失败说明仍在最小间隔内，避免 TOCTOU 双发
        String sendAtKey = SEND_AT_PREFIX + scene + ":" + email;
        Boolean first = redis.opsForValue().setIfAbsent(sendAtKey, "1", Duration.ofSeconds(interval));
        if (first == null || !first) {
            throw io.github.jiangbyte.light.types.exception.BizException.of(429, "发送过于频繁，请稍后再试");
        }
        // 3. 生成验证码并落 Redis
        String code = OtpUtil.randomDigits(length);
        redis.opsForValue().set(CODE_PREFIX + scene + ":" + email, code, Duration.ofSeconds(ttl));
        // 4. 邮件投递演示桩：真实环境替换为邮件服务调用
        log.info("[EMAIL-STUB] 发送邮箱验证码 scene={} email={} code={}", scene, email, code);
    }

    /**
     * 校验验证码：原子比较并删除（仅匹配才删，错码不烧有效码；忽略大小写）。
     */
    public boolean verify(String scene, String email, String code) {
        if (StrUtil.isBlank(code)) {
            return false;
        }
        String key = CODE_PREFIX + scene + ":" + email;
        return io.github.jiangbyte.light.infrastructure.cache.RedisScripts.compareAndDelete(
                redis, key, code.trim(), true);
    }

    /**
     * 带尝试次数上限的校验（对齐 gozero VerifyCapped）：成功清零，失败累计，达上限后拒绝。
     *
     * <p>用于绑定邮箱等可被委托目标的验证码校验，防暴力猜码。
     */
    public boolean verifyCapped(String scene, String email, String code, int maxAttempts) {
        if (StrUtil.isBlank(code)) {
            return false;
        }
        String ak = ATTEMPT_PREFIX + scene + ":" + email;
        if (maxAttempts > 0) {
            String raw = redis.opsForValue().get(ak);
            if (raw != null) {
                try {
                    if (Long.parseLong(raw) >= maxAttempts) {
                        return false;
                    }
                } catch (NumberFormatException ignored) {
                    // 非法计数按未达上限处理
                }
            }
        }
        if (verify(scene, email, code)) {
            redis.delete(ak);
            return true;
        }
        // 失败累加，首次写入时设置与验证码同级的 TTL
        Long n = redis.opsForValue().increment(ak);
        if (n != null && n == 1L) {
            long ttl = Math.min(Math.max(appConfig.getInt("otp.email_ttl_seconds", 300), 60), 1800);
            redis.expire(ak, Duration.ofSeconds(ttl));
        }
        return false;
    }
}
