package io.github.jiangbyte.light.system.api.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.system.api.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.system.api.auth.param.SendEmailCodeParam;

/**
 * 邮箱相关接口契约：登录验证码（公开）与绑定邮箱流程。
 */
public interface IAuthEmailApi {

    /**
     * 绑定邮箱-确认。
     */
    ApiResponse<Void> bindConfirm(BindEmailConfirmParam req);

    /**
     * 绑定邮箱-发送验证码。
     */
    ApiResponse<Void> bindSendCode(BindEmailSendParam req);

    /**
     * 发送邮箱登录验证码（公开）。
     */
    ApiResponse<Void> sendCode(SendEmailCodeParam req);
}
