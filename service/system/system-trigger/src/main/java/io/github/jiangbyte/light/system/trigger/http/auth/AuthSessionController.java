package io.github.jiangbyte.light.system.trigger.http.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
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

/**
 * 认证会话接口：验证码 / 登录 / 登出 / 公钥 / 二次确认。 路径与 docs/apis/system.md 保持一致，公开端点见 SaTokenWebConfig 白名单。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthSessionController implements IAuthSessionApi {

    private final IAuthSessionCase authSessionCase;

    /**
     * 认证-获取图形验证码（公开）。
     */
    @Override
    @GetMapping("/captcha")
    public ApiResponse<CaptchaResult> captcha() {
        return ApiResponse.ok(authSessionCase.captcha());
    }

    /**
     * 认证-登录（公开）。
     */
    @Override
    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@RequestBody @Valid LoginParam req) {
        return ApiResponse.ok(authSessionCase.login(req));
    }

    /**
     * 认证-登出。
     */
    @Override
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authSessionCase.logout();
        return ApiResponse.ok();
    }

    /**
     * 认证-获取国密公钥（公开）。
     */
    @Override
    @GetMapping("/public/key")
    public ApiResponse<PublicKeyResult> publicKey() {
        return ApiResponse.ok(authSessionCase.publicKey());
    }

    /**
     * 认证-二次确认（密码）。
     */
    @Override
    @PostMapping("/reauth")
    public ApiResponse<ReauthResult> reauth(@RequestBody @Valid ReauthParam req) {
        return ApiResponse.ok(authSessionCase.reauth(req));
    }
}
