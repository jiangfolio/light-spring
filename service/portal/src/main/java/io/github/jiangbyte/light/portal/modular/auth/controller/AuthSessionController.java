package io.github.jiangbyte.light.portal.modular.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.auth.dto.CaptchaResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.LoginReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.LoginResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.PublicKeyResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.ReauthReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.ReauthResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.RegisterReq;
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
public class AuthSessionController {

    private final AuthSessionService authSessionService;

    /**
     * GET /api/v1/auth/captcha：获取图形验证码（无需登录）。
     */
    @SaIgnore
    @GetMapping("/captcha")
    public ApiResponse<CaptchaResp> captcha() {
        return ApiResponse.ok(authSessionService.captcha());
    }

    /**
     * POST /api/v1/auth/login：登录（无需登录）。
     */
    @SaIgnore
    @PostMapping("/login")
    public ApiResponse<LoginResp> login(@RequestBody LoginReq req) {
        return ApiResponse.ok(authSessionService.login(req));
    }

    /**
     * POST /api/v1/auth/register：自助注册（无需登录）。
     */
    @SaIgnore
    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterReq req) {
        authSessionService.register(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/logout：登出。
     */
    @SaCheckLogin(type = "portal")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authSessionService.logout();
        return ApiResponse.ok();
    }

    /**
     * GET /api/v1/auth/public/key：获取国密公钥（无需登录）。
     */
    @SaIgnore
    @GetMapping("/public/key")
    public ApiResponse<PublicKeyResp> publicKey() {
        return ApiResponse.ok(authSessionService.publicKey());
    }

    /**
     * POST /api/v1/auth/reauth：敏感操作二次确认（密码）。
     */
    @SaCheckLogin(type = "portal")
    @PostMapping("/reauth")
    public ApiResponse<ReauthResp> reauth(@RequestBody ReauthReq req) {
        return ApiResponse.ok(authSessionService.reauth(req));
    }
}
