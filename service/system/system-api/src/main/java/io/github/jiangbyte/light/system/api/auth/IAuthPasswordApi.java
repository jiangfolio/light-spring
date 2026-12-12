package io.github.jiangbyte.light.system.api.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.dto.ChangePasswordReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotResetReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotSendCodeReq;

/**
 * 密码接口契约：修改密码与忘记密码流程。
 */
public interface IAuthPasswordApi {

    /**
     * 修改密码。
     */
    ApiResponse<Void> change(ChangePasswordReq req);

    /**
     * 忘记密码-重置（公开）。
     */
    ApiResponse<Void> forgotReset(ForgotResetReq req);

    /**
     * 忘记密码-发送验证码（公开）。
     */
    ApiResponse<Void> forgotSendCode(ForgotSendCodeReq req);
}
