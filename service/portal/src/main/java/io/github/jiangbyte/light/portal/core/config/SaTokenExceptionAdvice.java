package io.github.jiangbyte.light.portal.core.config;

import cn.dev33.satoken.exception.NotLoginException;
import io.github.jiangbyte.light.common.response.ApiResponse;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Sa-Token 未登录异常 → 统一 401 业务包络。 需高于 common 全局异常处理器的优先级，避免 401 被收敛成「系统内部错误」。
 */
@Order(0)
@RestControllerAdvice
public class SaTokenExceptionAdvice {

    /**
     * 未登录 / 会话过期 / 被顶下线：HTTP 200 + code 401，与包络约定一致。
     */
    @ExceptionHandler(NotLoginException.class)
    public ApiResponse<Void> handleNotLogin(NotLoginException ex) {
        return ApiResponse.fail(401, "未登录或登录已失效");
    }
}
