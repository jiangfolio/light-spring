package io.github.jiangbyte.light.portal.trigger.http.auth;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.auth.IAuthEmailApi;
import io.github.jiangbyte.light.portal.api.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.portal.api.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.portal.api.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.portal.cases.auth.service.IAuthEmailCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户邮箱验证码接口。
 */
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthEmailController implements IAuthEmailApi {

    private final IAuthEmailCase authEmailCase;

    /**
     * POST /api/v1/auth/email/send/code：发送邮箱登录验证码（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "sendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：sendCode",
            failSummary = "认证：sendCode失败：#{#safeError}")
    @PostMapping("/send/code")
    public ApiResponse<Void> sendCode(@RequestBody SendEmailCodeParam req) {
        authEmailCase.sendLoginCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/email/bind/send/code：绑定邮箱-发送验证码。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @Override
    @AuditLog(
            module = "认证",
            name = "bindSendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：bindSendCode",
            failSummary = "认证：bindSendCode失败：#{#safeError}")
    @PostMapping("/bind/send/code")
    public ApiResponse<Void> bindSendCode(@RequestBody BindEmailSendParam req) {
        authEmailCase.sendBindCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/email/bind/confirm：绑定邮箱-确认。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @Override
    @AuditLog(
            module = "认证",
            name = "bindConfirm",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：bindConfirm",
            failSummary = "认证：bindConfirm失败：#{#safeError}")
    @PostMapping("/bind/confirm")
    public ApiResponse<Void> bindConfirm(@RequestBody BindEmailConfirmParam req) {
        authEmailCase.confirmBind(req);
        return ApiResponse.ok();
    }
}
