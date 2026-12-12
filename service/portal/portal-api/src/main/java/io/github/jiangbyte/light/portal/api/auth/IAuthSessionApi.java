package io.github.jiangbyte.light.portal.api.auth;

import io.github.jiangbyte.light.portal.api.auth.dto.CaptchaResp;
import io.github.jiangbyte.light.portal.api.auth.dto.LoginReq;
import io.github.jiangbyte.light.portal.api.auth.dto.LoginResp;
import io.github.jiangbyte.light.portal.api.auth.dto.PublicKeyResp;
import io.github.jiangbyte.light.portal.api.auth.dto.ReauthReq;
import io.github.jiangbyte.light.portal.api.auth.dto.ReauthResp;
import io.github.jiangbyte.light.portal.api.auth.dto.RegisterReq;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户认证会话接口契约：验证码 / 登录 / 注册 / 登出 / 公钥 / 二次确认。
 */
public interface IAuthSessionApi {

    /**
     * 认证-获取图形验证码（公开）。
     */
    ApiResponse<CaptchaResp> captcha();

    /**
     * 认证-登录（公开）。
     */
    ApiResponse<LoginResp> login(LoginReq req);

    /**
     * 认证-自助注册（公开）。
     */
    ApiResponse<Void> register(RegisterReq req);

    /**
     * 认证-登出。
     */
    ApiResponse<Void> logout();

    /**
     * 认证-获取国密公钥（公开）。
     */
    ApiResponse<PublicKeyResp> publicKey();

    /**
     * 认证-二次确认（密码）。
     */
    ApiResponse<ReauthResp> reauth(ReauthReq req);
}
