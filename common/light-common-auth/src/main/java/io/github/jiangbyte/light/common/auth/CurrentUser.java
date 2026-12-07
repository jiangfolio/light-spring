package io.github.jiangbyte.light.common.auth;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** 当前登录人与请求元信息：登录时把用户名等快照写入 token 会话，避免高频回查 DB。 */
public final class CurrentUser {

  private CurrentUser() {}

  /** 当前登录用户 ID。 */
  public static long userId() {
    return StpUtil.getLoginIdAsLong();
  }

  /** 当前登录用户名（登录时写入 token 会话）。 */
  public static String username() {
    SaSession session = StpUtil.getTokenSession();
    Object value = session.get("username");
    return value == null ? "" : String.valueOf(value);
  }

  /** 当前登录用户昵称。 */
  public static String nickname() {
    SaSession session = StpUtil.getTokenSession();
    Object value = session.get("nickname");
    return value == null ? "" : String.valueOf(value);
  }

  /** 当前请求；非 Web 上下文返回 null。 */
  public static HttpServletRequest request() {
    ServletRequestAttributes attrs =
        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    return attrs == null ? null : attrs.getRequest();
  }

  /** 客户端 IP：优先代理头，避免网关后全是内网地址。 */
  public static String clientIp() {
    HttpServletRequest request = request();
    if (request == null) {
      return "";
    }
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      int comma = forwarded.indexOf(',');
      return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
    }
    String real = request.getHeader("X-Real-IP");
    return real != null && !real.isBlank() ? real.trim() : request.getRemoteAddr();
  }

  /** 从给定请求解析客户端 IP（拦截器等非 RequestContext 场景）。 */
  public static String clientIp(HttpServletRequest request) {
    if (request == null) {
      return "";
    }
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      int comma = forwarded.indexOf(',');
      return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
    }
    String real = request.getHeader("X-Real-IP");
    return real != null && !real.isBlank() ? real.trim() : request.getRemoteAddr();
  }

  /** User-Agent。 */
  public static String userAgent() {
    HttpServletRequest request = request();
    if (request == null) {
      return "";
    }
    String ua = request.getHeader("User-Agent");
    return ua == null ? "" : ua;
  }
}
