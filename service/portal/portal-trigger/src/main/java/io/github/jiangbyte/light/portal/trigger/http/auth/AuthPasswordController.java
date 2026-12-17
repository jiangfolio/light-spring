package io.github.jiangbyte.light.portal.trigger.http.auth;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.auth.IAuthPasswordApi;
import io.github.jiangbyte.light.portal.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.portal.cases.auth.service.IAuthPasswordCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户密码接口。
 */
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthPasswordController implements IAuthPasswordApi {

    private final IAuthPasswordCase authPasswordCase;

    /**
     * POST /api/v1/auth/password/change：修改密码。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @Override
    @AuditLog(
            module = "认证",
            name = "change",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：change",
            failSummary = "认证：change失败：#{#safeError}")
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody ChangePasswordParam req) {
        authPasswordCase.change(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/send/code：忘记密码-发送重置链接（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "forgotSendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotSendCode",
            failSummary = "认证：forgotSendCode失败：#{#safeError}")
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody ForgotSendCodeParam req) {
        authPasswordCase.forgotSendCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/reset：忘记密码-凭令牌重置（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "forgotReset",
            query = false,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotReset",
            failSummary = "认证：forgotReset失败：#{#safeError}")
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> forgotReset(@RequestBody ForgotResetParam req) {
        authPasswordCase.forgotReset(req);
        return ApiResponse.ok();
    }
}
