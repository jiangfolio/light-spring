package io.github.jiangbyte.light.portal.cases.auth.service;

import io.github.jiangbyte.light.portal.api.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.portal.api.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.portal.api.auth.param.SendEmailCodeParam;

/**
 * 门户邮箱绑定与邮箱登录验证码用例契约。
 */
public interface IAuthEmailCase {

    /**
     * 发送邮箱登录验证码（公开端点，图形验证码前置）。
     */
    void sendLoginCode(SendEmailCodeParam req);

    /**
     * 绑定邮箱-发送验证码。
     */
    void sendBindCode(BindEmailSendParam req);

    /**
     * 绑定邮箱-确认：校验验证码后写入当前用户邮箱。
     */
    void confirmBind(BindEmailConfirmParam req);
}
