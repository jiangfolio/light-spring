package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.types.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Duration;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 敏感操作二次确认票据：一次性、短有效期（X-Reauth-Ticket 请求头）。
 */
@Component
@RequiredArgsConstructor
public class ReauthSupport {

    /**
     * 二次确认票据请求头。
     */
    public static final String TICKET_HEADER = "X-Reauth-Ticket";

    private static final String KEY_PREFIX = "light:reauth:";
    private static final long TICKET_TTL_SECONDS = 300;

    private final StringRedisTemplate redis;

    /**
     * 为当前用户签发一次性票据（键内绑定属主，他人无法读取/消费）。
     */
    public String issue(long userId) {
        String ticket = IdUtil.fastSimpleUUID();
        redis.opsForValue().set(ticketKey(userId, ticket), "1", Duration.ofSeconds(TICKET_TTL_SECONDS));
        return ticket;
    }

    /**
     * 强制校验票据：缺失、失效、非本人均拒绝；通过即原子作废（对齐 gozero reauth 原子消费）。
     */
    public void require(long currentUserId) {
        // 1. 从请求头取票据
        String ticket = readTicket();
        if (StrUtil.isBlank(ticket)) {
            // 对齐 gozero：缺二次确认按 403（非 401 未登录）
            throw BizException.forbidden("敏感操作需二次确认");
        }
        // 2. 原子比较并删除（键含属主，仅本人可命中；成功即一次性作废）
        boolean ok =
                io.github.jiangbyte.light.infrastructure.cache.RedisScripts.compareAndDelete(
                        redis, ticketKey(currentUserId, ticket.trim()), "1", false);
        if (!ok) {
            throw BizException.forbidden("二次确认已失效，请重新验证");
        }
    }

    /**
     * 票据存在则校验，不存在则放行（可选场景）。
     */
    public void validateIfPresent(long currentUserId) {
        if (StrUtil.isNotBlank(readTicket())) {
            require(currentUserId);
        }
    }

    private String readTicket() {
        HttpServletRequest request = CurrentUser.request();
        return request == null ? null : request.getHeader(TICKET_HEADER);
    }

    /**
     * 票据键：prefix + userId + ":" + ticket（属主绑定，防他人消费）。
     */
    private String ticketKey(long userId, String ticket) {
        return KEY_PREFIX + userId + ":" + ticket;
    }
}
