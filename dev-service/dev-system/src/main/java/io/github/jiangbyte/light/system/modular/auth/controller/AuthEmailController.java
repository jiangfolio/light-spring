package io.github.jiangbyte.light.system.modular.auth.controller;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.system.modular.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.system.modular.auth.service.AuthEmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 邮箱相关接口：登录验证码（公开）与绑定邮箱流程。
 */
@Tag(name = "邮箱相关接口：登录验证码（公开）与绑定邮箱流程")
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthEmailController {

    private final AuthEmailService authEmailService;

    /**
     * 绑定邮箱-确认。
     */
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
    public Result<Void> bindConfirm(@RequestBody @Valid BindEmailConfirmParam req) {
        authEmailService.bindConfirm(req);
        return Result.success();
    }

    /**
     * 绑定邮箱-发送验证码。
     */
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
    public Result<Void> bindSendCode(@RequestBody @Valid BindEmailSendParam req) {
        authEmailService.sendBindCode(req);
        return Result.success();
    }

    /**
     * 发送邮箱登录验证码（公开）。
     */
    @AuditLog(
            module = "认证",
            name = "sendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：sendCode",
            failSummary = "认证：sendCode失败：#{#safeError}")
    @Operation(summary = "发送邮箱登录验证码（公开）")
    @NoRepeat
    @PostMapping("/send/code")
    public Result<Void> sendCode(@RequestBody @Valid SendEmailCodeParam req) {
        authEmailService.sendLoginCode(req);
        return Result.success();
    }
}
