package io.github.jiangbyte.light.portal.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.types.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 图形验证码校验：验证码一次性使用，校验即删除（防重放）。
 */
@Component
@RequiredArgsConstructor
public class CaptchaVerifier {

    /**
     * 验证码 Redis 键前缀（portal 命名空间，生成方与校验方共用）
     */
    public static final String CAPTCHA_KEY_PREFIX = LoginTypes.PORTAL + ":captcha:";

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 必须携带并校验通过（注册、发码、登录等强校验场景）。
     */
    public void require(String captchaId, String captchaCode) {
        // 1. 缺失验证码标识或答案直接拒绝
        if (StrUtil.isBlank(captchaId) || StrUtil.isBlank(captchaCode)) {
            throw BizException.badRequest("验证码不能为空");
        }
        // 2. 原子比较并删除：仅匹配才消费，错码不烧有效码（忽略大小写）
        boolean ok =
                io.github.jiangbyte.light.infrastructure.cache.RedisScripts.compareAndDelete(
                        stringRedisTemplate, CAPTCHA_KEY_PREFIX + captchaId.trim(), captchaCode.trim(), true);
        if (!ok) {
            throw BizException.badRequest("验证码错误");
        }
    }

    /**
     * 携带验证码标识时才校验（登录等可选场景，与 system 端行为一致）。
     */
    public void checkIfPresent(String captchaId, String captchaCode) {
        // 1. 未携带验证码标识时跳过（由账号锁定机制兜底防爆破）
        if (StrUtil.isBlank(captchaId)) {
            return;
        }
        // 2. 携带了标识则必须校验通过
        require(captchaId, captchaCode);
    }
}
