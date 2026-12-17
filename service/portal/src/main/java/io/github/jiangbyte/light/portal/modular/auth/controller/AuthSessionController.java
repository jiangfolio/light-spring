package io.github.jiangbyte.light.portal.modular.auth.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.auth.result.CaptchaResult;
import io.github.jiangbyte.light.portal.modular.auth.param.LoginParam;
import io.github.jiangbyte.light.portal.modular.auth.result.LoginResult;
import io.github.jiangbyte.light.portal.modular.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.portal.modular.auth.param.ReauthParam;
import io.github.jiangbyte.light.portal.modular.auth.result.ReauthResult;
import io.github.jiangbyte.light.portal.modular.auth.param.RegisterParam;
import io.github.jiangbyte.light.portal.modular.auth.service.AuthSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户认证会话接口。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthSessionController {

    private final AuthSessionService authSessionService;

    /**
     * GET /api/v1/auth/captcha：获取图形验证码（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "captcha",
            query = true,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：captcha",
            failSummary = "认证：captcha失败：#{#safeError}")
    @GetMapping("/captcha")
    public ApiResponse<CaptchaResult> captcha() {
        return ApiResponse.ok(authSessionService.captcha());
    }

    /**
     * POST /api/v1/auth/login：登录（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "登录",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGIN,
            summary = "认证：登录",
            failSummary = "认证：登录失败：#{#safeError}")
    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@RequestBody LoginParam req) {
        return ApiResponse.ok(authSessionService.login(req));
    }

    /**
     * POST /api/v1/auth/register：自助注册（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "注册",
            query = false,
            enabled = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：注册",
            failSummary = "认证：注册失败：#{#safeError}")
    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterParam req) {
        authSessionService.register(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/logout：登出。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @AuditLog(
            module = "认证",
            name = "退出",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGOUT,
            summary = "认证：退出",
            failSummary = "认证：退出失败：#{#safeError}")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authSessionService.logout();
        return ApiResponse.ok();
    }

    /**
     * GET /api/v1/auth/public/key：获取国密公钥（无需登录）。
     */
    @SaIgnore
    @AuditLog(
            module = "认证",
            name = "publicKey",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "认证：publicKey",
            failSummary = "认证：publicKey失败：#{#safeError}")
    @GetMapping("/public/key")
    public ApiResponse<PublicKeyResult> publicKey() {
        return ApiResponse.ok(authSessionService.publicKey());
    }

    /**
     * POST /api/v1/auth/reauth：敏感操作二次确认（密码）。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @AuditLog(
            module = "认证",
            name = "reauth",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：reauth",
            failSummary = "认证：reauth失败：#{#safeError}")
    @PostMapping("/reauth")
    public ApiResponse<ReauthResult> reauth(@RequestBody ReauthParam req) {
        return ApiResponse.ok(authSessionService.reauth(req));
    }
}
