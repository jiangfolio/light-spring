package io.github.jiangbyte.light.common.core.norepeat;

import cn.hutool.crypto.digest.DigestUtil;
import io.github.jiangbyte.light.common.cache.CacheKeys;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.SaTokenKits;
import io.github.jiangbyte.light.common.core.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Duration;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 防重复提交切面：Redis SET NX + TTL，避免先读后写窗口。
 */
@Aspect
@RequiredArgsConstructor
public class NoRepeatAspect {

    private final StringRedisTemplate redis;

    /**
     * 拦截标注了 {@link NoRepeat} 的方法。
     */
    @Around("@annotation(noRepeat)")
    public Object around(ProceedingJoinPoint joinPoint, NoRepeat noRepeat) throws Throwable {
        // 1. 解析登录主体；未登录用客户端 IP
        String loginType = "anon";
        String subject = CurrentUser.clientIp();
        if (SaTokenKits.SYSTEM.isLogin()) {
            loginType = "admin";
            subject = String.valueOf(SaTokenKits.SYSTEM.getLoginId());
        } else if (SaTokenKits.PORTAL.isLogin()) {
            loginType = "portal";
            subject = String.valueOf(SaTokenKits.PORTAL.getLoginId());
        }
        // 2. 请求路径与参数摘要
        String uri = currentUri();
        String bodyHash = DigestUtil.sha256Hex(Arrays.deepToString(joinPoint.getArgs()));
        String key = CacheKeys.noRepeat(loginType, subject, uri, bodyHash);
        int interval = Math.min(Math.max(noRepeat.interval(), 1), 60);
        // 3. 原子占位：失败即重复提交
        Boolean first = redis.opsForValue().setIfAbsent(key, "1", Duration.ofSeconds(interval));
        if (first == null || !first) {
            throw BizException.of(429, "请勿重复提交");
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            // 失败释放占位，允许调用方修正后重试
            redis.delete(key);
            throw ex;
        }
    }

    private static String currentUri() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return "";
        }
        HttpServletRequest request = attrs.getRequest();
        return request == null ? "" : request.getRequestURI();
    }
}
