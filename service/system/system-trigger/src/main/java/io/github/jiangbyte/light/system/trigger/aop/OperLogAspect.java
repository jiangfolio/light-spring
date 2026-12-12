package io.github.jiangbyte.light.system.trigger.aop;

import io.github.jiangbyte.light.system.infrastructure.support.*;
import io.github.jiangbyte.light.system.types.util.ApiPaths;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditSummary;
import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
 * 操作审计切面：拦截 system Controller，统一写 sys_oper_log。
 *
 * <p>非只读操作全部审计；只读仅记录敏感读白名单（audit.read_enabled 开启时）。低风险普通写（notice/file/shortcut）走异步外箱， 其余同步落库（对齐
 * gozero operlog_middleware）。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    /**
     * 敏感参数键：序列化摘要时掩码（对齐 gozero preview 敏感键集合）。
     */
    private static final Pattern SENSITIVE_KEY =
            Pattern.compile(
                    "(?i)(password|passwd|otp_code|otp|token|captcha|secret|authorization|private_key|cipher)");

    /**
     * 只读方法。
     */
    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    /**
     * 敏感读白名单（仅这些只读接口在 audit.read_enabled 时记录）。
     */
    private static final List<String> SENSITIVE_READ_SUFFIXES =
            List.of("/session/tokens", "/session/page", "/session/stats", "/file/download/url");

    private final AuditSupport auditSupport;
    private final AuditOutbox auditOutbox;
    private final AppConfigSupport appConfig;
    private final ObjectMapper objectMapper;

    @Around("execution(public * io.github.jiangbyte.light.system..*Controller.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 0. 清空上一次摘要，避免线程池复用串味
        AuditSummary.clear();
        HttpServletRequest request = currentRequest();
        long start = System.currentTimeMillis();
        long userId = 0;
        String username = "";
        if (request != null && SaTokenKits.SYSTEM.isLogin()) {
            userId = SaTokenKits.SYSTEM.getLoginIdAsLong();
            username = safeUsername();
        }
        // 1. 判定是否审计并预先组装（入外箱要在业务执行前）
        boolean audit = shouldAudit(request, userId);
        String module = "";
        String action = "";
        String reqBody = "";
        long asyncId = 0;
        if (audit) {
            String[] moduleAction = splitModuleAction(request.getRequestURI());
            module = moduleAction[0];
            action = moduleAction[1];
            reqBody = summarizeArgs(joinPoint.getArgs());
            if (AuditOutbox.shouldAsync(request.getRequestURI())) {
                asyncId =
                        auditOutbox.begin(
                                userId,
                                username,
                                module,
                                action,
                                request.getMethod(),
                                request.getRequestURI(),
                                reqBody,
                                CurrentUser.clientIp());
            }
        }
        // 2. 执行并落审计
        try {
            Object result = joinPoint.proceed();
            if (audit) {
                String resultFlag = "success";
                // 摘要优先，未写入时回落包络 message（对齐 gozero GetSummary → respResult.Message）
                String message = AuditSummary.get();
                if (result instanceof ApiResponse<?> resp) {
                    if (resp.getCode() != 200) {
                        resultFlag = "fail";
                    }
                    if (StrUtil.isBlank(message)) {
                        message = resp.getMessage() == null ? "" : resp.getMessage();
                    }
                }
                emit(
                        asyncId,
                        userId,
                        username,
                        module,
                        action,
                        request,
                        reqBody,
                        System.currentTimeMillis() - start,
                        resultFlag,
                        message);
                AuditSummary.clear();
            }
            return result;
        } catch (Throwable ex) {
            if (audit) {
                String message = AuditSummary.get();
                if (StrUtil.isBlank(message)) {
                    message = ex instanceof BizException biz ? biz.getMessage() : "系统内部错误";
                }
                emit(
                        asyncId,
                        userId,
                        username,
                        module,
                        action,
                        request,
                        reqBody,
                        System.currentTimeMillis() - start,
                        "fail",
                        message);
                AuditSummary.clear();
            }
            throw ex;
        }
    }

    /**
     * 同步落库或回填外箱。
     */
    private void emit(
            long asyncId,
            long userId,
            String username,
            String module,
            String action,
            HttpServletRequest request,
            String reqBody,
            long latencyMs,
            String result,
            String message) {
        try {
            if (asyncId != 0) {
                auditOutbox.finish(asyncId, result, message, latencyMs);
                return;
            }
            auditSupport.writeOperLog(
                    userId,
                    username,
                    module,
                    action,
                    request.getMethod(),
                    request.getRequestURI(),
                    reqBody,
                    latencyMs,
                    result,
                    message);
        } catch (Exception logEx) {
            log.error("操作审计记录失败", logEx);
        }
    }

    /**
     * 是否审计：跳过公开/二进制端点；只读仅敏感读白名单（read_enabled 时）。
     */
    private boolean shouldAudit(HttpServletRequest request, long userId) {
        if (request == null
                || userId == 0
                || ApiPaths.OPER_LOG_SKIP_PATHS.contains(request.getRequestURI())) {
            return false;
        }
        String method = request.getMethod();
        if (READ_METHODS.contains(method)) {
            if (!appConfig.getBool("audit.read_enabled", true)) {
                return false;
            }
            String uri = request.getRequestURI();
            return SENSITIVE_READ_SUFFIXES.stream().anyMatch(uri::endsWith);
        }
        return true;
    }

    /**
     * 从 URL 路径拆 module/action：剥掉 api 与 vN 版本段，首段为 module，其余以 / 拼接（对齐 gozero SplitModuleAction）。
     */
    private String[] splitModuleAction(String path) {
        String trimmed = path == null ? "" : path.trim();
        trimmed = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
        if (trimmed.endsWith("/") && trimmed.length() > 1) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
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
            return new String[]{parts.getFirst(), ""};
        }
        return new String[]{parts.getFirst(), String.join("/", parts.subList(1, parts.size()))};
    }

    /**
     * 参数摘要：过滤 Servlet/流对象 → JSON 化 → 敏感字段掩码 → 截断。
     */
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

    /**
     * 递归掩码敏感键（Jackson 3：ObjectNode.properties / put）。
     */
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
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest();
        }
        return null;
    }

    /**
     * 用户名读取失败不阻断审计（会话可能已被销毁）。
     */
    private String safeUsername() {
        try {
            return CurrentUser.username();
        } catch (Exception ex) {
            return "";
        }
    }
}
