package io.github.jiangbyte.light.system.api.auth;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.system.api.auth.param.LoginParam;
import io.github.jiangbyte.light.system.api.auth.result.LoginResult;
import io.github.jiangbyte.light.system.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.system.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.system.api.auth.result.ReauthResult;

/**
 * 认证会话接口契约：验证码 / 登录 / 登出 / 公钥 / 二次确认。
 */
public interface IAuthSessionApi {

    /**
     * 认证-获取图形验证码（公开）。
     */
    Result<CaptchaResult> captcha();

    /**
     * 认证-登录（公开）。
     */
    Result<LoginResult> login(LoginParam req);

    /**
     * 认证-登出。
     */
    Result<Void> logout();

    /**
     * 认证-获取国密公钥（公开）。
     */
    Result<PublicKeyResult> publicKey();

    /**
     * 认证-二次确认（密码）。
     */
    Result<ReauthResult> reauth(ReauthParam req);
}
