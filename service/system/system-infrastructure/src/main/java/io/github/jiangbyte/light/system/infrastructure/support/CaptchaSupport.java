package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;

import java.io.ByteArrayOutputStream;
import java.time.Duration;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 图形验证码：hutool 生成 + Redis 存储，一次性校验。
 */
@Component
@RequiredArgsConstructor
public class CaptchaSupport {
    /**
     * 管理端验证码键前缀（对齐 gozero admin:captcha:）。
     */
    private static final String KEY_PREFIX = "admin:captcha:";

    private final StringRedisTemplate redis;
    private final AppConfigSupport appConfig;

    /**
     * 签发结果：验证码 ID 与 data URL 图片。
     */
    public record IssuedCaptcha(String captchaId, String captchaImage) {
    }

    /**
     * 签发验证码：生成图、落 Redis，返回 ID 与图片。
     */
    public IssuedCaptcha issue() {
        // 1. 读取长度与 TTL 配置并钳位到合法区间
        int length = Math.min(Math.max(appConfig.getInt("captcha.length", 4), 3), 8);
        long ttl = Math.min(Math.max(appConfig.getInt("captcha.ttl_seconds", 120), 10), 600);
        // 2. 生成图形验证码与一次性 ID，答案写入 Redis
        CircleCaptcha captcha = new CircleCaptcha(120, 44, length, 2);
        String captchaId = IdUtil.fastSimpleUUID();
        redis
                .opsForValue()
                .set(KEY_PREFIX + captchaId, captcha.getCode().toLowerCase(), Duration.ofSeconds(ttl));
        // 3. 编码为裸 base64 返回（对齐 gozero stripDataURI；前端自行补 data: 前缀）
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        captcha.write(out);
        String image = Base64.encode(out.toByteArray());
        return new IssuedCaptcha(captchaId, image);
    }

    /**
     * 校验并消费验证码：原子比较并删除（仅匹配才删，错码不烧有效码；忽略大小写）。
     */
    public boolean verify(String captchaId, String code) {
        // 1. 空参直接失败
        if (StrUtil.isBlank(captchaId) || StrUtil.isBlank(code)) {
            return false;
        }
        // 2. 原子比较并删除，仅匹配才消费
        return io.github.jiangbyte.light.infrastructure.cache.RedisScripts.compareAndDelete(
                redis, KEY_PREFIX + captchaId.trim(), code.trim(), true);
    }
}
