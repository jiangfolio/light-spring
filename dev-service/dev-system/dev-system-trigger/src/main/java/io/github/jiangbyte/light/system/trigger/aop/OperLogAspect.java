package io.github.jiangbyte.light.system.trigger.aop;

import io.github.jiangbyte.light.system.infrastructure.support.*;
import io.github.jiangbyte.light.shared.config.AppSecurityProperties;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.audit.AuditSummary;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;
import io.github.jiangbyte.light.shared.core.CurrentUser;
import io.github.jiangbyte.light.shared.core.SaTokenKits;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.shared.core.response.Result;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.stereotype.Component;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 操作审计切面：拦截 system Controller，统一写 sys_oper_log。
 *
 * <p>非只读操作全部审计；只读仅记录敏感读白名单（audit.read_enabled 开启时）。低风险普通写（notice/file/shortcut）走异步外箱， 其余同步落库（对齐
 * 本项目 operlog_middleware）。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OperLogAspect {

    /**
     * 敏感参数键：序列化摘要时掩码。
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
    private final AppSecurityProperties securityProperties;
    private final ObjectMapper objectMapper;

    @Around("@annotation(io.github.jiangbyte.light.shared.core.audit.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = currentRequest();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), joinPoint.getTarget().getClass());
        AuditLog classAudit =
                AnnotatedElementUtils.findMergedAnnotation(joinPoint.getTarget().getClass(), AuditLog.class);
        AuditLog methodAudit = AnnotatedElementUtils.findMergedAnnotation(method, AuditLog.class);
        AuditLog resolved = resolveAudit(classAudit, methodAudit);
        if (resolved == null
                || !resolved.enabled()
                || resolved.manual()
                || resolved.category() != AuditLog.Category.OPERATION
                || !appConfig.getBool("audit.enabled", true)
                || (resolved.query() && !appConfig.getBool("audit.read_enabled", true))) {
            return joinPoint.proceed();
        }
        long start = System.currentTimeMillis();
        long userId = 0;
        String username = "";
        if (request != null && SaTokenKits.SYSTEM.isLogin()) {
            userId = SaTokenKits.SYSTEM.getLoginIdAsLong();
            username = safeUsername();
        }
        // 1. 组装显式声明的审计元信息。
        String module =
                StrUtil.blankToDefault(
                        resolved.module(),
                        classAudit == null ? "" : StrUtil.blankToDefault(classAudit.module(), ""));
        String action =
                StrUtil.blankToDefault(
                        resolved.name(), actionName(method.getName()));
        String reqBody = "";
        if (request != null) {
            reqBody = summarizeArgs(joinPoint.getArgs());
            reqBody =
                    appConfig.getBool("audit.params.enabled", true)
                            ? StrUtil.maxLength(
                                    reqBody,
                                    Math.max(
                                            0,
                                            appConfig.getInt("audit.param.max_length", 2000)))
                            : "";
        }
        long asyncId =
                auditOutbox.begin(
                        userId,
                        username,
                        module,
                        action,
                        request == null ? "" : request.getMethod(),
                        request == null ? "" : request.getRequestURI(),
                        reqBody,
                        CurrentUser.clientIp());
        // 2. 执行并落审计
        try {
            Object result = joinPoint.proceed();
            String resultFlag = "success";
            if (result instanceof Result<?> response && response.getCode() != 200) {
                resultFlag = "fail";
            }
            String message =
                    "success".equals(resultFlag)
                            ? successSummary(resolved, method, joinPoint.getArgs(), result, module, action)
                            : failureSummary(resolved, method, joinPoint.getArgs(), null, module, action);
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
            return result;
        } catch (Throwable ex) {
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
                    failureSummary(resolved, method, joinPoint.getArgs(), ex, module, action));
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

    private AuditLog resolveAudit(AuditLog classAudit, AuditLog methodAudit) {
        return methodAudit != null ? methodAudit : classAudit;
    }

    private String actionName(String method) {
        return switch (method) {
            case "page", "loginPage", "operPage" -> "分页查询";
            case "detail" -> "查询详情";
            case "list" -> "查询列表";
            case "tree" -> "查询树";
            case "create", "add" -> "创建";
            case "update", "edit" -> "修改";
            case "delete" -> "删除";
            case "export" -> "导出";
            case "login" -> "登录";
            case "logout" -> "退出";
            case "register" -> "注册";
            default -> method;
        };
    }

    private String successSummary(
            AuditLog audit,
            Method method,
            Object[] args,
            Object result,
            String module,
            String action) {
        if (StrUtil.isNotBlank(audit.summary())) {
            return evaluate(
                    audit.summary(), method, args, result, null, module + "：" + action);
        }
        if (result instanceof Result<?> response && response.getData() != null) {
            Object data = response.getData();
            if (data instanceof Page<?> page) {
                return action
                        + "，本页 "
                        + page.getRecords().size()
                        + " 条，合计 "
                        + page.getTotal()
                        + " 条";
            }
            if (data instanceof Collection<?> values) {
                return action + "，共 " + values.size() + " 条";
            }
        }
        return module + "：" + action;
    }

    private String failureSummary(
            AuditLog audit,
            Method method,
            Object[] args,
            Throwable error,
            String module,
            String action) {
        if (StrUtil.isNotBlank(audit.failSummary())) {
            return evaluate(
                    audit.failSummary(), method, args, null, error, module + "：" + action + "失败");
        }
        String reason =
                error instanceof BizException ? StrUtil.blankToDefault(error.getMessage(), "操作失败")
                        : error == null ? "操作失败" : "系统内部异常";
        return module + "：" + action + "失败：" + reason;
    }

    /**
     * 是否审计：跳过公开/二进制端点；只读仅敏感读白名单（read_enabled 时）。
     */
    private boolean shouldAudit(HttpServletRequest request, long userId) {
        if (request == null
                || userId == 0
                || securityProperties.isOperLogSkipPath(request.getRequestURI())) {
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
     * 从 URL 路径拆 module/action：剥掉 api 与 vN 版本段，首段为 module，其余以 / 拼接。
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

    private static String evaluate(
            String expression,
            Method method,
            Object[] args,
            Object result,
            Throwable error,
            String fallback) {
        if (StrUtil.isBlank(expression)) {
            return StrUtil.blankToDefault(fallback, "业务操作");
        }
        try {
            StandardEvaluationContext context = new StandardEvaluationContext();
            String[] names = new DefaultParameterNameDiscoverer().getParameterNames(method);
            if (names != null) {
                for (int i = 0; i < names.length && i < args.length; i++) {
                    context.setVariable(names[i], args[i]);
                }
            }
            for (int i = 0; i < args.length; i++) {
                context.setVariable("p" + i, args[i]);
            }
            if (result != null) {
                context.setVariable("result", result);
                if (result instanceof Result<?> response && response.getData() != null) {
                    context.setVariable("data", response.getData());
                }
            }
            if (error != null) {
                context.setVariable("error", error);
                context.setVariable(
                        "safeError",
                        error instanceof BizException
                                ? StrUtil.blankToDefault(error.getMessage(), "操作失败")
                                : "系统内部异常");
            } else {
                context.setVariable("safeError", "操作失败");
            }
            Expression parsed =
                    new SpelExpressionParser()
                            .parseExpression(expression, new TemplateParserContext());
            Object value = parsed.getValue(context);
            return value == null
                    ? StrUtil.blankToDefault(fallback, "业务操作")
                    : String.valueOf(value);
        } catch (Exception exception) {
            return StrUtil.blankToDefault(fallback, "业务操作") + "（摘要求值失败）";
        }
    }
}
