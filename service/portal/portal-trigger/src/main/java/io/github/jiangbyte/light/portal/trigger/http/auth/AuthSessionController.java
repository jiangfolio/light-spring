package io.github.jiangbyte.light.portal.trigger.http.auth;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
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

/**
 * 门户认证会话接口。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthSessionController implements IAuthSessionApi {

    private final IAuthSessionCase authSessionCase;

    /**
     * GET /api/v1/auth/captcha：获取图形验证码（无需登录）。
     */
    @SaIgnore
    @Override
    @GetMapping("/captcha")
    public ApiResponse<CaptchaResult> captcha() {
        return ApiResponse.ok(authSessionCase.captcha());
    }

    /**
     * POST /api/v1/auth/login：登录（无需登录）。
     */
    @SaIgnore
    @Override
    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@RequestBody LoginParam req) {
        return ApiResponse.ok(authSessionCase.login(req));
    }

    /**
     * POST /api/v1/auth/register：自助注册（无需登录）。
     */
    @SaIgnore
    @Override
    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterParam req) {
        authSessionCase.register(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/logout：登出。
     */
    @SaCheckLogin(type = "portal")
    @Override
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authSessionCase.logout();
        return ApiResponse.ok();
    }

    /**
     * GET /api/v1/auth/public/key：获取国密公钥（无需登录）。
     */
    @SaIgnore
    @Override
    @GetMapping("/public/key")
    public ApiResponse<PublicKeyResult> publicKey() {
        return ApiResponse.ok(authSessionCase.publicKey());
    }

    /**
     * POST /api/v1/auth/reauth：敏感操作二次确认（密码）。
     */
    @SaCheckLogin(type = "portal")
    @Override
    @PostMapping("/reauth")
    public ApiResponse<ReauthResult> reauth(@RequestBody ReauthParam req) {
        return ApiResponse.ok(authSessionCase.reauth(req));
    }
}
