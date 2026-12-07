package io.github.jiangbyte.light.system.core.support;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** 敏感操作二次确认票据：一次性、短有效期（X-Reauth-Ticket 请求头）。 */
@Component
@RequiredArgsConstructor
public class ReauthSupport {

  /** 二次确认票据请求头。 */
  public static final String TICKET_HEADER = "X-Reauth-Ticket";

  private static final String KEY_PREFIX = "light:reauth:";
  private static final long TICKET_TTL_SECONDS = 300;

  private final StringRedisTemplate redis;

  /** 为当前用户签发一次性票据。 */
  public String issue(long userId) {
    String ticket = IdUtil.fastSimpleUUID();
    redis
        .opsForValue()
        .set(KEY_PREFIX + ticket, String.valueOf(userId), Duration.ofSeconds(TICKET_TTL_SECONDS));
    return ticket;
  }

  /** 强制校验票据：缺失、失效、非本人均拒绝；通过即作废。 */
  public void require(long currentUserId) {
    // 1. 从请求头取票据
    String ticket = readTicket();
    if (StrUtil.isBlank(ticket)) {
      // 对齐 gozero：缺二次确认按 403（非 401 未登录）
      throw BizException.forbidden("敏感操作需二次确认");
    }
    // 2. 校验并一次性作废
    String key = KEY_PREFIX + ticket;
    String owner = redis.opsForValue().get(key);
    if (owner == null) {
      throw BizException.forbidden("二次确认已失效，请重新验证");
    }
    redis.delete(key);
    // 3. 票据必须属于当前登录人
    if (!owner.equals(String.valueOf(currentUserId))) {
      throw BizException.forbidden("二次确认票据无效");
    }
  }

  /** 票据存在则校验，不存在则放行（可选场景）。 */
  public void validateIfPresent(long currentUserId) {
    if (StrUtil.isNotBlank(readTicket())) {
      require(currentUserId);
    }
  }

  private String readTicket() {
    HttpServletRequest request = CurrentUser.request();
    return request == null ? null : request.getHeader(TICKET_HEADER);
  }
}
