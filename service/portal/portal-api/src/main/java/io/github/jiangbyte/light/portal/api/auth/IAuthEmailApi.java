package io.github.jiangbyte.light.portal.api.auth;

import io.github.jiangbyte.light.portal.api.auth.dto.BindEmailConfirmReq;
import io.github.jiangbyte.light.portal.api.auth.dto.BindEmailSendReq;
import io.github.jiangbyte.light.portal.api.auth.dto.SendEmailCodeReq;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户邮箱相关接口契约：登录验证码（公开）与绑定邮箱流程。
 */
public interface IAuthEmailApi {

    /**
     * 发送邮箱登录验证码（公开）。
     */
    ApiResponse<Void> sendCode(SendEmailCodeReq req);

    /**
     * 绑定邮箱-发送验证码。
     */
    ApiResponse<Void> bindSendCode(BindEmailSendReq req);

    /**
     * 绑定邮箱-确认。
     */
    ApiResponse<Void> bindConfirm(BindEmailConfirmReq req);
}
