package io.github.jiangbyte.light.portal.api.auth;

import io.github.jiangbyte.light.portal.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.portal.api.auth.param.LoginParam;
import io.github.jiangbyte.light.portal.api.auth.result.LoginResult;
import io.github.jiangbyte.light.portal.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.portal.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.portal.api.auth.result.ReauthResult;
import io.github.jiangbyte.light.portal.api.auth.param.RegisterParam;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户认证会话接口契约：验证码 / 登录 / 注册 / 登出 / 公钥 / 二次确认。
 */
public interface IAuthSessionApi {

    /**
     * 认证-获取图形验证码（公开）。
     */
    ApiResponse<CaptchaResult> captcha();

    /**
     * 认证-登录（公开）。
     */
    ApiResponse<LoginResult> login(LoginParam req);

    /**
     * 认证-自助注册（公开）。
     */
    ApiResponse<Void> register(RegisterParam req);

    /**
     * 认证-登出。
     */
    ApiResponse<Void> logout();

    /**
     * 认证-获取国密公钥（公开）。
     */
    ApiResponse<PublicKeyResult> publicKey();

    /**
     * 认证-二次确认（密码）。
     */
    ApiResponse<ReauthResult> reauth(ReauthParam req);
}
