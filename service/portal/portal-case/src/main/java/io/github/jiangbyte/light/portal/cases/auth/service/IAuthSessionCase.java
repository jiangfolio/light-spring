package io.github.jiangbyte.light.portal.cases.auth.service;

import io.github.jiangbyte.light.portal.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.portal.api.auth.param.LoginParam;
import io.github.jiangbyte.light.portal.api.auth.result.LoginResult;
import io.github.jiangbyte.light.portal.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.portal.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.portal.api.auth.result.ReauthResult;
import io.github.jiangbyte.light.portal.api.auth.param.RegisterParam;

/**
 * 门户认证会话用例契约：验证码、登录、注册、登出、公钥与二次确认。
 */
public interface IAuthSessionCase {

    /**
     * 签发图形验证码。
     */
    CaptchaResult captcha();

    /**
     * 返回国密公钥（前端用于 SM2 加密密码）。
     */
    PublicKeyResult publicKey();

    /**
     * 自助注册：校验验证码与密码策略后创建门户用户。
     */
    void register(RegisterParam req);

    /**
     * 登录：账密或邮箱验证码，成功签发 Sa-Token 会话。
     */
    LoginResult login(LoginParam req);

    /**
     * 登出当前会话并写审计。
     */
    void logout();

    /**
     * 敏感操作二次确认：校验当前密码并签发一次性票据。
     */
    ReauthResult reauth(ReauthParam req);
}
