package io.github.jiangbyte.light.system.modular.auth.controller;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.system.modular.auth.service.AuthPasswordService;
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
 * 密码接口：修改密码与忘记密码流程。
 */
@Tag(name = "密码接口：修改密码与忘记密码流程")
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthPasswordController {

    private final AuthPasswordService authPasswordService;

    /**
     * 修改密码。
     */
    @AuditLog(
            module = "认证",
            name = "change",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：change",
            failSummary = "认证：change失败：#{#safeError}")
    @Operation(summary = "修改密码")
    @NoRepeat
    @PostMapping("/change")
    public Result<Void> change(@RequestBody @Valid ChangePasswordParam req) {
        authPasswordService.change(req);
        return Result.success();
    }

    /**
     * 忘记密码-重置（公开）。
     */
    @AuditLog(
            module = "认证",
            name = "forgotReset",
            query = false,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotReset",
            failSummary = "认证：forgotReset失败：#{#safeError}")
    @Operation(summary = "忘记密码-重置（公开）")
    @NoRepeat
    @PostMapping("/forgot/reset")
    public Result<Void> forgotReset(@RequestBody @Valid ForgotResetParam req) {
        authPasswordService.forgotReset(req);
        return Result.success();
    }

    /**
     * 忘记密码-发送验证码（公开）。
     */
    @AuditLog(
            module = "认证",
            name = "forgotSendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotSendCode",
            failSummary = "认证：forgotSendCode失败：#{#safeError}")
    @Operation(summary = "忘记密码-发送验证码（公开）")
    @NoRepeat
    @PostMapping("/forgot/send/code")
    public Result<Void> forgotSendCode(@RequestBody @Valid ForgotSendCodeParam req) {
        authPasswordService.forgotSendCode(req);
        return Result.success();
    }
}
