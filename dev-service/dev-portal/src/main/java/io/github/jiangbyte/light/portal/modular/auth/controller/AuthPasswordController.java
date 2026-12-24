package io.github.jiangbyte.light.portal.modular.auth.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.portal.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.portal.modular.auth.service.AuthPasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 门户密码接口。
 */
@Tag(name = "门户密码接口")
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthPasswordController {

    private final AuthPasswordService authPasswordService;

    /**
     * POST /api/v1/auth/password/change：修改密码。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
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
    public Result<Void> change(@RequestBody ChangePasswordParam req) {
        authPasswordService.change(req);
        return Result.success();
    }

    /**
     * POST /api/v1/auth/password/forgot/send/code：忘记密码-发送重置链接（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "forgotSendCode",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotSendCode",
            failSummary = "认证：forgotSendCode失败：#{#safeError}")
    @Operation(summary = "忘记密码-发送重置链接（无需登录）")
    @NoRepeat
    @PostMapping("/forgot/send/code")
    public Result<Void> forgotSendCode(@RequestBody ForgotSendCodeParam req) {
        authPasswordService.forgotSendCode(req);
        return Result.success();
    }

    /**
     * POST /api/v1/auth/password/forgot/reset：忘记密码-凭令牌重置（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "forgotReset",
            query = false,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：forgotReset",
            failSummary = "认证：forgotReset失败：#{#safeError}")
    @Operation(summary = "忘记密码-凭令牌重置（无需登录）")
    @NoRepeat
    @PostMapping("/forgot/reset")
    public Result<Void> forgotReset(@RequestBody ForgotResetParam req) {
        authPasswordService.forgotReset(req);
        return Result.success();
    }
}
