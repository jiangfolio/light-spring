package io.github.jiangbyte.light.system.trigger.http.auth;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.auth.IAuthSessionApi;
import io.github.jiangbyte.light.system.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.system.api.auth.param.LoginParam;
import io.github.jiangbyte.light.system.api.auth.result.LoginResult;
import io.github.jiangbyte.light.system.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.system.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.system.api.auth.result.ReauthResult;
import io.github.jiangbyte.light.system.cases.auth.service.IAuthSessionCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 认证会话接口：验证码 / 登录 / 登出 / 公钥 / 二次确认。 路径与 docs/apis/system.md 保持一致，公开端点见 SaTokenWebConfig 白名单。
 */
@Tag(name = "认证会话接口：验证码 / 登录 / 登出 / 公钥 / 二次确认")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthSessionController implements IAuthSessionApi {

    private final IAuthSessionCase authSessionCase;

    /**
     * 认证-获取图形验证码（公开）。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "captcha",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：captcha",
            failSummary = "认证：captcha失败：#{#safeError}")
    @Operation(summary = "认证-获取图形验证码（公开）")
    @GetMapping("/captcha")
    public Result<CaptchaResult> captcha() {
        return Result.success(authSessionCase.captcha());
    }

    /**
     * 认证-登录（公开）。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "登录",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGIN,
            summary = "认证：登录",
            failSummary = "认证：登录失败：#{#safeError}")
    @Operation(summary = "认证-登录（公开）")
    @NoRepeat
    @PostMapping("/login")
    public Result<LoginResult> login(@RequestBody @Valid LoginParam req) {
        return Result.success(authSessionCase.login(req));
    }

    /**
     * 认证-登出。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "退出",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGOUT,
            summary = "认证：退出",
            failSummary = "认证：退出失败：#{#safeError}")
    @Operation(summary = "认证-登出")
    @NoRepeat
    @PostMapping("/logout")
    public Result<Void> logout() {
        authSessionCase.logout();
        return Result.success();
    }

    /**
     * 认证-获取国密公钥（公开）。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "publicKey",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "认证：publicKey",
            failSummary = "认证：publicKey失败：#{#safeError}")
    @Operation(summary = "认证-获取国密公钥（公开）")
    @GetMapping("/public/key")
    public Result<PublicKeyResult> publicKey() {
        return Result.success(authSessionCase.publicKey());
    }

    /**
     * 认证-二次确认（密码）。
     */
    @Override
    @AuditLog(
            module = "认证",
            name = "reauth",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：reauth",
            failSummary = "认证：reauth失败：#{#safeError}")
    @Operation(summary = "认证-二次确认（密码）")
    @NoRepeat
    @PostMapping("/reauth")
    public Result<ReauthResult> reauth(@RequestBody @Valid ReauthParam req) {
        return Result.success(authSessionCase.reauth(req));
    }
}
