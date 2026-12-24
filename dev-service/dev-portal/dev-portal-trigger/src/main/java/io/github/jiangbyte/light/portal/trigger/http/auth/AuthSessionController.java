package io.github.jiangbyte.light.portal.trigger.http.auth;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.portal.api.auth.IAuthSessionApi;
import io.github.jiangbyte.light.portal.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.portal.api.auth.param.LoginParam;
import io.github.jiangbyte.light.portal.api.auth.result.LoginResult;
import io.github.jiangbyte.light.portal.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.portal.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.portal.api.auth.result.ReauthResult;
import io.github.jiangbyte.light.portal.api.auth.param.RegisterParam;
import io.github.jiangbyte.light.portal.cases.auth.service.IAuthSessionCase;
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
 * 门户认证会话接口。
 */
@Tag(name = "门户认证会话接口")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthSessionController implements IAuthSessionApi {

    private final IAuthSessionCase authSessionCase;

    /**
     * GET /api/v1/auth/captcha：获取图形验证码（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "captcha",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：captcha",
            failSummary = "认证：captcha失败：#{#safeError}")
    @Operation(summary = "获取图形验证码（无需登录）")
    @GetMapping("/captcha")
    public Result<CaptchaResult> captcha() {
        return Result.success(authSessionCase.captcha());
    }

    /**
     * POST /api/v1/auth/login：登录（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "登录",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGIN,
            summary = "认证：登录",
            failSummary = "认证：登录失败：#{#safeError}")
    @Operation(summary = "登录（无需登录）")
    @NoRepeat
    @PostMapping("/login")
    public Result<LoginResult> login(@RequestBody LoginParam req) {
        return Result.success(authSessionCase.login(req));
    }

    /**
     * POST /api/v1/auth/register：自助注册（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "注册",
            query = false,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：注册",
            failSummary = "认证：注册失败：#{#safeError}")
    @Operation(summary = "自助注册（无需登录）")
    @NoRepeat
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterParam req) {
        authSessionCase.register(req);
        return Result.success();
    }

    /**
     * POST /api/v1/auth/logout：登出。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @Override
    @AuditLog(
            module = "认证",
            name = "退出",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGOUT,
            summary = "认证：退出",
            failSummary = "认证：退出失败：#{#safeError}")
    @Operation(summary = "登出")
    @NoRepeat
    @PostMapping("/logout")
    public Result<Void> logout() {
        authSessionCase.logout();
        return Result.success();
    }

    /**
     * GET /api/v1/auth/public/key：获取国密公钥（无需登录）。
     */
    @SaIgnore
    @Override
    @AuditLog(
            module = "认证",
            name = "publicKey",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "认证：publicKey",
            failSummary = "认证：publicKey失败：#{#safeError}")
    @Operation(summary = "获取国密公钥（无需登录）")
    @GetMapping("/public/key")
    public Result<PublicKeyResult> publicKey() {
        return Result.success(authSessionCase.publicKey());
    }

    /**
     * POST /api/v1/auth/reauth：敏感操作二次确认（密码）。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @Override
    @AuditLog(
            module = "认证",
            name = "reauth",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：reauth",
            failSummary = "认证：reauth失败：#{#safeError}")
    @Operation(summary = "敏感操作二次确认（密码）")
    @NoRepeat
    @PostMapping("/reauth")
    public Result<ReauthResult> reauth(@RequestBody ReauthParam req) {
        return Result.success(authSessionCase.reauth(req));
    }
}
