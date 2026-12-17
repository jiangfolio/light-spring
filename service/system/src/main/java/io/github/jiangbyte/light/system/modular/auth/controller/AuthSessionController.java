package io.github.jiangbyte.light.system.modular.auth.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.auth.result.CaptchaResult;
import io.github.jiangbyte.light.system.modular.auth.param.LoginParam;
import io.github.jiangbyte.light.system.modular.auth.result.LoginResult;
import io.github.jiangbyte.light.system.modular.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.system.modular.auth.param.ReauthParam;
import io.github.jiangbyte.light.system.modular.auth.result.ReauthResult;
import io.github.jiangbyte.light.system.modular.auth.service.AuthSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证会话接口：验证码 / 登录 / 登出 / 公钥 / 二次确认。 路径与 docs/apis/system.md 保持一致，公开端点见 SaTokenWebConfig 白名单。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@AuditLog(module = "认证")
public class AuthSessionController {

    private final AuthSessionService authSessionService;

    /**
     * 认证-获取图形验证码（公开）。
     */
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
     * 认证-登录（公开）。
     */
    @AuditLog(
            module = "认证",
            name = "登录",
            query = false,
            enabled = false,
            category = AuditLog.Category.LOGIN,
            summary = "认证：登录",
            failSummary = "认证：登录失败：#{#safeError}")
    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@RequestBody @Valid LoginParam req) {
        return ApiResponse.ok(authSessionService.login(req));
    }

    /**
     * 认证-登出。
     */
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
     * 认证-获取国密公钥（公开）。
     */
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
     * 认证-二次确认（密码）。
     */
    @AuditLog(
            module = "认证",
            name = "reauth",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "认证：reauth",
            failSummary = "认证：reauth失败：#{#safeError}")
    @PostMapping("/reauth")
    public ApiResponse<ReauthResult> reauth(@RequestBody @Valid ReauthParam req) {
        return ApiResponse.ok(authSessionService.reauth(req));
    }
}
