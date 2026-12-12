package io.github.jiangbyte.light.portal.modular.audit.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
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
import org.springframework.web.util.ContentCachingResponseWrapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 操作审计过滤器（对齐 gozero portal operlog 中间件）：审计已登录用户的非只读请求；只读仅记敏感读白名单（read_enabled 时）。 成功/失败按 HTTP 状态或包络
 * code 判定；低风险 file/shortcut 走异步外箱，其余同步落库。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperLogFilter extends OncePerRequestFilter {

    /**
     * 只读方法。
     */
    private static final Set<String> SKIP_METHODS =
            Set.of(HttpMethod.GET.name(), HttpMethod.HEAD.name(), HttpMethod.OPTIONS.name());

    /**
     * 敏感读白名单（仅这些只读接口在 read_enabled 时记录）。
     */
    private static final List<String> SENSITIVE_READ_SUFFIXES =
            List.of("/session/tokens", "/session/page", "/session/stats", "/file/download/url");

    /**
     * 二进制流端点：不审计（避免大 body 驻留内存）。
     */
    private static final Set<String> BINARY_PATHS =
            Set.of("/api/v1/file/upload/part", "/api/v1/file/signed");

    /**
     * 审计预览只取前缀字节，避免大 body 拖垮内存
     */
    private static final int PREVIEW_BYTES = 4096;

    /**
     * 摘要入库最大字符数（列宽 2000，留余量）
     */
    private static final int MAX_PREVIEW_CHARS = 1800;

    private static final Set<String> SENSITIVE_KEY_WORDS =
            Set.of("password", "passwd", "token", "secret", "authorization", "private_key", "cipher");

    private final AuditOperLogWriter auditOperLogWriter;
    private final AuditOutbox auditOutbox;
    private final BizUserMapper bizUserMapper;
    private final SysConfigReader sysConfigReader;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 1. 仅审计已登录请求（公开登录/注册/找回不写 oper_log）
        if (!isLogin()) {
            return true;
        }
        String method = request.getMethod();
        String uri = request.getRequestURI();
        // 2. 只读：仅敏感读白名单（read_enabled 时）
        if (SKIP_METHODS.contains(method)) {
            if (!sysConfigReader.boolValue("audit.read_enabled", true)) {
                return true;
            }
            return SENSITIVE_READ_SUFFIXES.stream().noneMatch(uri::endsWith);
        }
        // 3. 二进制端点不审计
        return BINARY_PATHS.contains(uri);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        AuditSummary.clear();
        // 1. 预读请求体（可重放），响应缓冲用于读取包络 code
        CachedBodyRequest cachedReq = new CachedBodyRequest(request);
        ContentCachingResponseWrapper cachedResp = new ContentCachingResponseWrapper(response);
        // 2. 预先组装审计元信息（入外箱需在业务执行前）
        long userId = currentUserId();
        String username = usernameOf(userId);
        String[] moduleAction = splitModuleAction(request.getRequestURI());
        String reqBody = maskPreview(cachedReq.getBody());
        long asyncId =
                AuditOutbox.shouldAsync(request.getRequestURI())
                        ? auditOutbox.begin(
                        userId,
                        username,
                        moduleAction[0],
                        moduleAction[1],
                        request.getMethod(),
                        request.getRequestURI(),
                        reqBody,
                        clientIp(request))
                        : 0L;
        try {
            filterChain.doFilter(cachedReq, cachedResp);
        } finally {
            long latency = System.currentTimeMillis() - start;
            // 3. 结果：HTTP>=400 或包络 code != 200 记为失败；摘要优先
            String result = cachedResp.getStatus() >= 400 ? "fail" : "success";
            String message = AuditSummary.get();
            Integer envelopeCode = readEnvelopeCode(cachedResp);
            if (envelopeCode != null && envelopeCode != 200) {
                result = "fail";
                if (message == null || message.isBlank()) {
                    message = readEnvelopeMessage(cachedResp);
                }
            }
            try {
                if (asyncId != 0) {
                    auditOutbox.finish(asyncId, result, message, latency);
                } else {
                    writeSync(userId, username, moduleAction, request, reqBody, latency, result, message);
                }
            } catch (Exception ex) {
                log.error("写操作审计日志失败 path={}", request.getRequestURI(), ex);
            } finally {
                cachedResp.copyBodyToResponse();
                AuditSummary.clear();
            }
        }
    }

    /**
     * 同步落库（经 V2 链写入器）。
     */
    private void writeSync(
            long userId,
            String username,
            String[] moduleAction,
            HttpServletRequest request,
            String reqBody,
            long latencyMs,
            String result,
            String message) {
        SysOperLog row = new SysOperLog();
        row.setUserId(userId);
        row.setUsername(username);
        row.setModule(moduleAction[0]);
        row.setAction(moduleAction[1]);
        row.setMethod(request.getMethod());
        row.setPath(request.getRequestURI());
        row.setReqBody(reqBody);
        row.setIp(clientIp(request));
        row.setLatencyMs((int) latencyMs);
        row.setResult(result);
        row.setMessage(message);
        row.setCreatedAt(LocalDateTime.now());
        auditOperLogWriter.write(row);
    }

    /**
     * 读取响应包络 code；非 JSON 返回 null。
     */
    private Integer readEnvelopeCode(ContentCachingResponseWrapper response) {
        JsonNode node = readResponseJson(response);
        if (node != null && node.has("code") && node.get("code").isNumber()) {
            return node.get("code").asInt();
        }
        return null;
    }

    /**
     * 读取响应包络 message。
     */
    private String readEnvelopeMessage(ContentCachingResponseWrapper response) {
        JsonNode node = readResponseJson(response);
        if (node != null && node.has("message") && node.get("message").isTextual()) {
            return nullToEmpty(node.get("message").asText());
        }
        return "";
    }

    private JsonNode readResponseJson(ContentCachingResponseWrapper response) {
        try {
            byte[] body = response.getContentAsByteArray();
            if (body == null || body.length == 0) {
                return null;
            }
            return objectMapper.readTree(new String(body, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 请求体脱敏预览：JSON 按敏感键打码；非 JSON 但疑似敏感整体打码；最后按字符截断。
     */
    private String maskPreview(byte[] content) {
        if (content == null || content.length == 0) {
            return "";
        }
        int limit = Math.min(content.length, PREVIEW_BYTES);
        String preview = new String(content, 0, limit, StandardCharsets.UTF_8);
        JsonNode node = readJson(preview);
        if (node != null && node.isObject()) {
            maskSensitive((ObjectNode) node);
            preview = node.toString();
        } else if (looksSensitiveRaw(preview)) {
            preview = "***";
        }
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

    private long currentUserId() {
        try {
            return isLogin() ? SaTokenKits.PORTAL.getLoginIdAsLong() : 0L;
        } catch (Exception ex) {
            return 0L;
        }
    }

    private String usernameOf(long userId) {
        if (userId <= 0) {
            return "";
        }
        BizUser user =
                bizUserMapper.selectOne(
                        new LambdaQueryWrapper<BizUser>()
                                .select(BizUser::getUsername)
                                .eq(BizUser::getId, userId));
        return user == null ? "" : nullToEmpty(user.getUsername());
    }

    private static boolean isLogin() {
        try {
            return SaTokenKits.PORTAL.isLogin();
        } catch (Exception ex) {
            return false;
        }
    }

    private static String clientIp(HttpServletRequest request) {
        String ip = io.github.jiangbyte.light.common.auth.CurrentUser.clientIp(request);
        if (ip != null && !ip.isEmpty()) {
            return ip;
        }
        return request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    /**
     * 从 URL 路径拆 module/action：剥掉 api 与 vN 版本段，首段为 module，其余用 / 拼接为 action。
     */
    static String[] splitModuleAction(String path) {
        String trimmed = path == null ? "" : path.trim();
        trimmed = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
        trimmed =
                trimmed.endsWith("/") && trimmed.length() > 1
                        ? trimmed.substring(0, trimmed.length() - 1)
                        : trimmed;
        if (trimmed.isEmpty()) {
            return new String[]{"", ""};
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
            return new String[]{"", trimmed};
        }
        if (parts.size() == 1) {
            return new String[]{parts.getFirst(), parts.getFirst()};
        }
        return new String[]{parts.getFirst(), String.join("/", parts.subList(1, parts.size()))};
    }

    /**
     * 可重放请求体包装：构造时一次性缓存 body，供审计预览与业务读取。
     */
    private static final class CachedBodyRequest extends HttpServletRequestWrapper {
        private final byte[] body;

        CachedBodyRequest(HttpServletRequest request) throws IOException {
            super(request);
            this.body = request.getInputStream().readAllBytes();
        }

        byte[] getBody() {
            return body;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bais = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return bais.read();
                }

                @Override
                public boolean isFinished() {
                    return bais.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    // 同步读取，无需异步监听
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            String charset = getCharacterEncoding();
            return new BufferedReader(
                    new InputStreamReader(
                            getInputStream(),
                            charset == null
                                    ? StandardCharsets.UTF_8
                                    : java.nio.charset.Charset.forName(charset)));
        }
    }
}
