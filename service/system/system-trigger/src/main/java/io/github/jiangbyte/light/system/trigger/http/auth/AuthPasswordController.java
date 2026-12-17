package io.github.jiangbyte.light.system.trigger.http.auth;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.IAuthPasswordApi;
import io.github.jiangbyte.light.system.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.system.cases.auth.service.IAuthPasswordCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 密码接口：修改密码与忘记密码流程。
 */
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthPasswordController implements IAuthPasswordApi {

    private final IAuthPasswordCase authPasswordCase;

    /**
     * 修改密码。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "change",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：change",
            failSummary = "认证：change失败：#{#safeError}")
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody @Valid ChangePasswordParam req) {
        authPasswordCase.change(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-重置（公开）。
     */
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
    public ApiResponse<Void> forgotReset(@RequestBody @Valid ForgotResetParam req) {
        authPasswordCase.forgotReset(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-发送验证码（公开）。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "forgotSendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotSendCode",
            failSummary = "认证：forgotSendCode失败：#{#safeError}")
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody @Valid ForgotSendCodeParam req) {
        authPasswordCase.forgotSendCode(req);
        return ApiResponse.ok();
    }
}
