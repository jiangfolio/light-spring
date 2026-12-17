package io.github.jiangbyte.light.portal.trigger.aop;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;
import io.github.jiangbyte.light.portal.cases.audit.service.AuditOutbox;
import io.github.jiangbyte.light.portal.infrastructure.support.SysConfigReader;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.response.ApiResponse;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Portal 显式接口审计：方法成功或失败后，把完整事件投递到持久化外箱。
 */
@Slf4j
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class PortalOperLogAspect {

    private static final Pattern SENSITIVE =
            Pattern.compile("(?i)(password|passwd|otp|token|captcha|secret|authorization|private_key|cipher)");

    private final AuditOutbox auditOutbox;
    private final SysConfigReader appConfig;
    private final ObjectMapper objectMapper;

    @Around("@annotation(io.github.jiangbyte.light.infrastructure.security.audit.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = currentRequest();
        Method method =
                AopUtils.getMostSpecificMethod(
                        ((MethodSignature) joinPoint.getSignature()).getMethod(),
                        joinPoint.getTarget().getClass());
        AuditLog classAudit =
                AnnotatedElementUtils.findMergedAnnotation(
                        joinPoint.getTarget().getClass(), AuditLog.class);
        AuditLog methodAudit = AnnotatedElementUtils.findMergedAnnotation(method, AuditLog.class);
        AuditLog audit = methodAudit != null ? methodAudit : classAudit;
        if (audit == null
                || !audit.enabled()
                || audit.manual()
                || audit.category() != AuditLog.Category.OPERATION
                || !appConfig.boolValue("audit.enabled", true)
                || (audit.query() && !appConfig.boolValue("audit.read_enabled", true))) {
            return joinPoint.proceed();
        }
        long started = System.currentTimeMillis();
        long userId = 0;
        String username = "";
        try {
            userId = CurrentUser.userId();
            username = CurrentUser.username();
        } catch (Exception ignored) {
        }
        String module =
                StrUtil.blankToDefault(
                        audit.module(),
                        classAudit == null ? "门户" : StrUtil.blankToDefault(classAudit.module(), "门户"));
        String action =
                StrUtil.blankToDefault(
                        audit.name(), actionName(method.getName()));
        String body =
                appConfig.boolValue("audit.params.enabled", true)
                        ? StrUtil.maxLength(
                                summarizeArgs(joinPoint.getArgs()),
                                Math.max(0, appConfig.intValue("audit.param.max_length", 2000)))
                        : "";
        long outboxId =
                auditOutbox.begin(
                        userId,
                        username,
                        module,
                        action,
                        request == null ? "" : request.getMethod(),
                        request == null ? "" : request.getRequestURI(),
                        body,
                        CurrentUser.clientIp());
        try {
            Object result = joinPoint.proceed();
            String flag =
                    result instanceof ApiResponse<?> response && response.getCode() != 200
                            ? "fail"
                            : "success";
            String message =
                    "success".equals(flag)
                            ? successSummary(audit, method, joinPoint.getArgs(), result, module, action)
                            : failureSummary(audit, method, joinPoint.getArgs(), null, module, action);
            auditOutbox.finish(
                    outboxId, flag, message, System.currentTimeMillis() - started);
            return result;
        } catch (Throwable error) {
            auditOutbox.finish(
                    outboxId,
                    "fail",
                    failureSummary(
                            audit, method, joinPoint.getArgs(), error, module, action),
                    System.currentTimeMillis() - started);
            throw error;
        }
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
        if (result instanceof ApiResponse<?> response && response.getData() != null) {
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
                error instanceof BizException
                        ? StrUtil.blankToDefault(error.getMessage(), "操作失败")
                        : error == null ? "操作失败" : "系统内部异常";
        return module + "：" + action + "失败：" + reason;
    }

    private String summarizeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        List<Object> values = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            String name = arg.getClass().getName();
            if (name.startsWith("jakarta.servlet")
                    || name.startsWith("org.springframework")
                    || arg instanceof byte[]
                    || name.startsWith("java.io")
                    || name.startsWith("org.springframework.web.multipart")) {
                continue;
            }
            values.add(arg);
        }
        if (values.isEmpty()) {
            return "";
        }
        try {
            JsonNode node = objectMapper.valueToTree(values.size() == 1 ? values.getFirst() : values);
            mask(node);
            return node.toString();
        } catch (Exception exception) {
            return "";
        }
    }

    private void mask(JsonNode node) {
        if (node instanceof ObjectNode object) {
            for (Map.Entry<String, JsonNode> entry : new ArrayList<>(object.properties())) {
                if (SENSITIVE.matcher(entry.getKey()).find()) {
                    object.put(entry.getKey(), "******");
                } else {
                    mask(entry.getValue());
                }
            }
        } else if (node != null && node.isArray()) {
            node.forEach(this::mask);
        }
    }

    private HttpServletRequest currentRequest() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                ? attrs.getRequest()
                : null;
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
                if (result instanceof ApiResponse<?> response && response.getData() != null) {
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
