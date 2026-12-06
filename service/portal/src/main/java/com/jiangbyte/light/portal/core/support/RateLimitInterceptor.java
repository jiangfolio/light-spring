package com.jiangbyte.light.portal.core.support;

import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.appcfg.AppConfigService;
import com.jiangbyte.light.common.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** C 端公开接口按 IP 周期限流（对齐 gozero portal:rl:）。 覆盖登录/注册/发码/找回、验证码、公钥。 */
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

  private static final String KEY_PREFIX = "portal:rl:";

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
        quota = Math.max(appConfig.getInt("ratelimit.c.captcha_quota", 60), 1);
        suffix = "captcha:";
      }
      case "pubkey" -> {
        quota = Math.max(appConfig.getInt("ratelimit.c.public_key_quota", 60), 1);
        suffix = "pubkey:";
      }
      default -> {
        quota = Math.max(appConfig.getInt("ratelimit.c.login_quota", 20), 1);
        suffix = "login:";
      }
    }
    // 2. 按 IP 计数；首击设 TTL
    String ip = clientIp(request);
    String key = KEY_PREFIX + suffix + ip;
    Long count = redis.opsForValue().increment(key);
    if (count != null && count == 1L) {
      redis.expire(key, Duration.ofSeconds(period));
    }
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
        || uri.endsWith("/auth/register")
        || uri.endsWith("/auth/email/send/code")
        || uri.endsWith("/auth/password/forgot/send/code")
        || uri.endsWith("/auth/password/forgot/reset")) {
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

  private String clientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (StrUtil.isNotBlank(forwarded)) {
      int comma = forwarded.indexOf(',');
      return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
    }
    String real = request.getHeader("X-Real-IP");
    if (StrUtil.isNotBlank(real)) {
      return real.trim();
    }
    String remote = request.getRemoteAddr();
    return StrUtil.blankToDefault(remote, "unknown");
  }
}
