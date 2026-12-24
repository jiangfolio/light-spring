package io.github.jiangbyte.light.portal.trigger.http.auth;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.shared.core.response.Result;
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
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 门户邮箱验证码接口。
 */
@Tag(name = "门户邮箱验证码接口")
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
    @Operation(summary = "发送邮箱登录验证码（无需登录）")
    @NoRepeat
    @PostMapping("/send/code")
    public Result<Void> sendCode(@RequestBody SendEmailCodeParam req) {
        authEmailCase.sendLoginCode(req);
        return Result.success();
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
    @Operation(summary = "绑定邮箱-发送验证码")
    @NoRepeat
    @PostMapping("/bind/send/code")
    public Result<Void> bindSendCode(@RequestBody BindEmailSendParam req) {
        authEmailCase.sendBindCode(req);
        return Result.success();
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
    @Operation(summary = "绑定邮箱-确认")
    @NoRepeat
    @PostMapping("/bind/confirm")
    public Result<Void> bindConfirm(@RequestBody BindEmailConfirmParam req) {
        authEmailCase.confirmBind(req);
        return Result.success();
    }
}
