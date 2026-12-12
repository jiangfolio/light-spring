package io.github.jiangbyte.light.system.trigger.interceptor;

import io.github.jiangbyte.light.system.infrastructure.support.*;
import io.github.jiangbyte.light.infrastructure.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.types.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理端按 IP 周期限流（对齐 gozero admin:rl: / PeriodLimit）。 覆盖登录/发码/找回/二次确认/改密/验证码/公钥。
 */
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final String KEY_PREFIX = "admin:rl:";

    /**
     * 对齐 gozero PeriodLimit：原子 INCR；首击设 EXPIRE；键存在但无 TTL 时补设，防永不失效。
     */
    private static final DefaultRedisScript<Long> PERIOD_INCR_SCRIPT = new DefaultRedisScript<>();

    static {
        PERIOD_INCR_SCRIPT.setResultType(Long.class);
        PERIOD_INCR_SCRIPT.setScriptText(
                """
                        local current = redis.call('INCR', KEYS[1])
                        if current == 1 then
                          redis.call('EXPIRE', KEYS[1], ARGV[1])
                        else
                          local ttl = redis.call('TTL', KEYS[1])
                          if ttl < 0 then
                            redis.call('EXPIRE', KEYS[1], ARGV[1])
                          end
                        end
                        return current
                        """);
    }

    private final StringRedisTemplate redis;
    private final AppConfigService appConfig;

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler) {
        String kind = pick(request.getRequestURI());
        if (kind == null) {
            return true;
        }
        // 1. 读周期与配额（热更新）
        int period = Math.max(appConfig.getInt("ratelimit.period_seconds", 60), 1);
        int quota;
        String suffix;
        switch (kind) {
            case "captcha" -> {
                quota = Math.max(appConfig.getInt("ratelimit.b.captcha_quota", 60), 1);
                suffix = "captcha:";
            }
            case "pubkey" -> {
                quota = Math.max(appConfig.getInt("ratelimit.b.public_key_quota", 60), 1);
                suffix = "pubkey:";
            }
            default -> {
                quota = Math.max(appConfig.getInt("ratelimit.b.login_quota", 20), 1);
                suffix = "login:";
            }
        }
        // 2. 按 IP 原子计数窗口，超配额拒绝
        String ip = CurrentUser.clientIp(request);
        if (ip == null || ip.isBlank()) {
            ip = "unknown";
        }
        String key = KEY_PREFIX + suffix + ip;
        Long count = redis.execute(PERIOD_INCR_SCRIPT, List.of(key), String.valueOf(period));
        if (count != null && count > quota) {
            throw BizException.of(429, "请求过于频繁，请稍后再试");
        }
        return true;
    }

    private String pick(String uri) {
        if (uri == null) {
            return null;
        }
        if (uri.endsWith("/auth/login")
                || uri.endsWith("/auth/email/send/code")
                || uri.endsWith("/auth/password/forgot/send/code")
                || uri.endsWith("/auth/password/forgot/reset")
                || uri.endsWith("/auth/reauth")
                || uri.endsWith("/auth/password/change")) {
            return "login";
        }
        if (uri.endsWith("/auth/captcha")) {
            return "captcha";
        }
        if (uri.endsWith("/auth/public/key")) {
            return "pubkey";
        }
        return null;
    }
}
