package io.github.jiangbyte.light.system.core.support;

import cn.dev33.satoken.stp.StpUtil;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 操作审计切面：拦截 system 全部 Controller 方法，统一写 sys_oper_log。 跳过公开端点与二进制流端点；audit.read_enabled=false
 * 时仅记变更操作。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

  /** 敏感参数键：序列化摘要时掩码。 */
  private static final Pattern SENSITIVE_KEY =
      Pattern.compile("(?i)(password|otp_code|otp|token|captcha|secret|authorization)");

  private final AuditSupport auditSupport;
  private final AppConfigSupport appConfig;
  private final ObjectMapper objectMapper;

  @Around("execution(public * io.github.jiangbyte.light.system..*Controller.*(..))")
  public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
    // 1. 先取请求上下文与登录快照（登出后 session 即销毁，事后取不到）
    HttpServletRequest request = currentRequest();
    long start = System.currentTimeMillis();
    long userId = 0;
    String username = "";
    if (request != null && StpUtil.isLogin()) {
      userId = StpUtil.getLoginIdAsLong();
      username = safeUsername();
    }
    // 2. 放行业务逻辑并按结果写审计
    try {
      Object result = joinPoint.proceed();
      writeOperLog(
          request, userId, username, result, null, System.currentTimeMillis() - start, joinPoint);
      return result;
    } catch (Throwable ex) {
      writeOperLog(
          request, userId, username, null, ex, System.currentTimeMillis() - start, joinPoint);
      throw ex;
    }
  }

  private void writeOperLog(
      HttpServletRequest request,
      long userId,
      String username,
      Object result,
      Throwable ex,
      long latencyMs,
      ProceedingJoinPoint joinPoint) {
    try {
      // 1. 无请求上下文、未登录、免审计端点直接跳过
      if (request == null
          || userId == 0
          || ApiPaths.OPER_LOG_SKIP_PATHS.contains(request.getRequestURI())) {
        return;
      }
      String method = request.getMethod();
      // 2. 只读操作在 audit.read_enabled=false 时不记
      boolean readEnabled = appConfig.getBool("audit.read_enabled", true);
      if (!readEnabled
          && !"POST".equalsIgnoreCase(method)
          && !"PUT".equalsIgnoreCase(method)
          && !"DELETE".equalsIgnoreCase(method)) {
        return;
      }
      // 3. 解析模块与动作（/api/v1/{module}/{a}/{b} → module、a.b）
      String[] segments = request.getRequestURI().replaceFirst("^/api/v1/", "").split("/");
      String module = segments.length > 0 ? segments[0] : "";
      String action =
          segments.length > 1
              ? String.join(".", Arrays.copyOfRange(segments, 1, segments.length))
              : "";
      // 4. 组装脱敏后的请求摘要
      String reqBody = summarizeArgs(joinPoint.getArgs());
      // 5. 判定结果与说明
      String resultFlag = "success";
      String message = "";
      if (ex != null) {
        resultFlag = "fail";
        message =
            ex instanceof io.github.jiangbyte.light.common.exception.BizException biz
                ? biz.getMessage()
                : "系统内部错误";
      } else if (result instanceof io.github.jiangbyte.light.common.response.ApiResponse<?> resp) {
        if (resp.getCode() != 200) {
          resultFlag = "fail";
        }
        message = resp.getMessage() == null ? "" : resp.getMessage();
      }
      // 6. 落库
      auditSupport.writeOperLog(
          userId,
          username,
          module,
          action,
          method,
          request.getRequestURI(),
          reqBody,
          latencyMs,
          resultFlag,
          message);
    } catch (Exception logEx) {
      log.error("操作审计记录失败", logEx);
    }
  }

  /** 参数摘要：过滤 Servlet/流对象 → JSON 化 → 敏感字段掩码 → 截断。 */
  private String summarizeArgs(Object[] args) {
    if (args == null || args.length == 0) {
      return "";
    }
    List<Object> simple = new ArrayList<>();
    for (Object arg : args) {
      if (arg == null) {
        continue;
      }
      String name = arg.getClass().getName();
      if (name.startsWith("jakarta.servlet")
          || name.startsWith("org.springframework")
          || arg instanceof byte[]
          || name.startsWith("java.io")) {
        continue;
      }
      simple.add(arg);
    }
    if (simple.isEmpty()) {
      return "";
    }
    try {
      JsonNode node = objectMapper.valueToTree(simple.size() == 1 ? simple.getFirst() : simple);
      mask(node);
      String text = node.toString();
      return text.length() > 2000 ? text.substring(0, 2000) : text;
    } catch (Exception ex) {
      return "";
    }
  }

  /** 递归掩码敏感键（Jackson 3：ObjectNode.properties / put）。 */
  private void mask(JsonNode node) {
    if (node == null) {
      return;
    }
    if (node instanceof ObjectNode obj) {
      List<Map.Entry<String, JsonNode>> entries = new ArrayList<>(obj.properties());
      for (Map.Entry<String, JsonNode> entry : entries) {
        if (SENSITIVE_KEY.matcher(entry.getKey()).find()) {
          obj.put(entry.getKey(), "******");
        } else {
          mask(entry.getValue());
        }
      }
    } else if (node.isArray()) {
      node.forEach(this::mask);
    }
  }

  private HttpServletRequest currentRequest() {
    if (RequestContextHolder.getRequestAttributes()
        instanceof ServletRequestAttributes attrs) {
      return attrs.getRequest();
    }
    return null;
  }

  /** 用户名读取失败不阻断审计（会话可能已被销毁）。 */
  private String safeUsername() {
    try {
      return CurrentUser.username();
    } catch (Exception ex) {
      return "";
    }
  }
}
