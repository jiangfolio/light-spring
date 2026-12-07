package io.github.jiangbyte.light.portal.modular.audit.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 操作审计过滤器：portal.md 标注「Auth + OperLog」的写操作接口写 sys_oper_log； GET/HEAD/OPTIONS 跳过以控制日志量（与 gozero 端
 * OperLog 中间件行为一致）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperLogFilter extends OncePerRequestFilter {

  /** 记录操作审计的接口（均为非 GET） */
  private static final Set<String> OPERLOG_PATHS =
      Set.of(
          "/api/v1/auth/logout",
          "/api/v1/auth/reauth",
          "/api/v1/auth/email/bind/confirm",
          "/api/v1/auth/email/bind/send/code",
          "/api/v1/auth/password/change",
          "/api/v1/file/upload/abort",
          "/api/v1/file/upload/complete",
          "/api/v1/file/upload/init",
          "/api/v1/file/upload/part/url");

  private static final Set<String> SKIP_METHODS =
      Set.of(HttpMethod.GET.name(), HttpMethod.HEAD.name(), HttpMethod.OPTIONS.name());

  /** 审计预览只取前缀字节，避免大 body 拖垮内存 */
  private static final int PREVIEW_BYTES = 4096;

  /** 摘要入库最大字符数（列宽 2000，留余量） */
  private static final int MAX_PREVIEW_CHARS = 1800;

  private static final Set<String> SENSITIVE_KEY_WORDS =
      Set.of("password", "passwd", "token", "secret", "authorization", "private_key", "cipher");

  private final AuditOperLogWriter auditOperLogWriter;
  private final BizUserMapper bizUserMapper;
  private final ObjectMapper objectMapper;

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    // 1. 只审计登记过的写操作接口；GET/HEAD/OPTIONS 直接放行
    String method = request.getMethod();
    if (SKIP_METHODS.contains(method)) {
      return true;
    }
    return !OPERLOG_PATHS.contains(request.getRequestURI());
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long start = System.currentTimeMillis();
    // 1. 缓存请求体，业务读完后用于脱敏预览（上限 1MB，防止超大请求体驻留内存）
    ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(request, 1024 * 1024);
    try {
      filterChain.doFilter(wrapped, response);
    } finally {
      // 2. 落审计；失败仅记错误日志，不影响业务响应
      try {
        writeOperLog(wrapped, response, System.currentTimeMillis() - start);
      } catch (Exception ex) {
        log.error("写操作审计日志失败 path={}", request.getRequestURI(), ex);
      }
    }
  }

  /** 组装并写入操作审计行。 */
  private void writeOperLog(
      ContentCachingRequestWrapper request, HttpServletResponse response, long latencyMs) {
    // 1. 操作人：从当前 portal 会话取用户ID，再按主键补用户名（仅显式列）
    long userId = 0L;
    try {
      if (StpUtil.isLogin()) {
        userId = StpUtil.getLoginIdAsLong();
      }
    } catch (Exception ex) {
      log.debug("操作审计取当前用户失败: {}", ex.getMessage());
    }
    String username = "";
    if (userId > 0) {
      BizUser user =
          bizUserMapper.selectOne(
              new LambdaQueryWrapper<BizUser>()
                  .select(BizUser::getUsername)
                  .eq(BizUser::getId, userId));
      username = user == null ? "" : nullToEmpty(user.getUsername());
    }
    // 2. 模块/动作：剥掉 api 与版本段，首段为 module，其余用 / 拼接为 action
    String[] moduleAction = splitModuleAction(request.getRequestURI());
    // 3. 结果：HTTP 非 2xx 记失败（业务失败在包络 code 层，恒 HTTP 200，与 gozero 一致）
    String result = response.getStatus() >= 400 ? "fail" : "success";
    // 4. 写 SM3 链式审计行
    SysOperLog row = new SysOperLog();
    row.setUserId(userId);
    row.setUsername(username);
    row.setModule(moduleAction[0]);
    row.setAction(moduleAction[1]);
    row.setMethod(request.getMethod());
    row.setPath(request.getRequestURI());
    row.setReqBody(maskBodyPreview(request));
    row.setIp(request.getRemoteAddr() == null ? "" : request.getRemoteAddr());
    row.setLatencyMs((int) latencyMs);
    row.setResult(result);
    row.setMessage("");
    row.setCreatedAt(LocalDateTime.now());
    auditOperLogWriter.write(row);
  }

  /** 请求体脱敏预览：JSON 按敏感键打码；非 JSON 但疑似敏感整体打码；最后按字符截断。 */
  private String maskBodyPreview(ContentCachingRequestWrapper request) {
    // 1. 取已缓存 body 前缀
    byte[] content = request.getContentAsByteArray();
    if (content.length == 0) {
      return "";
    }
    int limit = Math.min(content.length, PREVIEW_BYTES);
    String preview = new String(content, 0, limit, StandardCharsets.UTF_8);
    // 2. JSON 形态：敏感字段值替换为 ***
    JsonNode node = readJson(preview);
    if (node != null && node.isObject()) {
      maskSensitive((ObjectNode) node);
      preview = node.toString();
    } else if (looksSensitiveRaw(preview)) {
      // 3. 非 JSON 原文若含敏感语义，整体打码
      preview = "***";
    }
    // 4. 控制入库长度
    return preview.length() > MAX_PREVIEW_CHARS ? preview.substring(0, MAX_PREVIEW_CHARS) : preview;
  }

  private JsonNode readJson(String raw) {
    try {
      return objectMapper.readTree(raw);
    } catch (Exception ex) {
      return null;
    }
  }

  private void maskSensitive(ObjectNode node) {
    for (String key : new ArrayList<>(node.propertyNames())) {
      if (sensitiveKey(key)) {
        node.put(key, "***");
      }
    }
  }

  private boolean sensitiveKey(String key) {
    String lower = key.toLowerCase();
    return SENSITIVE_KEY_WORDS.stream().anyMatch(lower::contains);
  }

  private boolean looksSensitiveRaw(String raw) {
    String lower = raw.toLowerCase();
    return lower.contains("password") || lower.contains("private_key") || lower.contains("token");
  }

  private static String nullToEmpty(String value) {
    return value == null ? "" : value;
  }

  /** 从 URL 路径拆 module/action：剥掉 api 与 vN 版本段，首段为 module，其余用 / 拼接为 action。 */
  static String[] splitModuleAction(String path) {
    String trimmed = path == null ? "" : path.trim();
    trimmed = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
    trimmed =
        trimmed.endsWith("/") && trimmed.length() > 1
            ? trimmed.substring(0, trimmed.length() - 1)
            : trimmed;
    if (trimmed.isEmpty()) {
      return new String[] {"", ""};
    }
    List<String> parts = new ArrayList<>();
    for (String seg : trimmed.split("/")) {
      if (seg.isEmpty() || "api".equals(seg)) {
        continue;
      }
      if (seg.length() >= 2
          && seg.charAt(0) == 'v'
          && seg.chars().skip(1).allMatch(Character::isDigit)) {
        continue;
      }
      parts.add(seg);
    }
    if (parts.isEmpty()) {
      return new String[] {"", trimmed};
    }
    if (parts.size() == 1) {
      return new String[] {parts.getFirst(), parts.getFirst()};
    }
    return new String[] {parts.getFirst(), String.join("/", parts.subList(1, parts.size()))};
  }
}
