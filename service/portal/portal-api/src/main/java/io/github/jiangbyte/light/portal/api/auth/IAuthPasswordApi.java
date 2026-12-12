package io.github.jiangbyte.light.portal.api.auth;

import io.github.jiangbyte.light.portal.api.auth.dto.ChangePasswordReq;
import io.github.jiangbyte.light.portal.api.auth.dto.ForgotResetReq;
import io.github.jiangbyte.light.portal.api.auth.dto.ForgotSendCodeReq;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户密码接口契约：修改密码与忘记密码流程。
 */
public interface IAuthPasswordApi {

    /**
     * 修改密码。
     */
    ApiResponse<Void> change(ChangePasswordReq req);

    /**
     * 忘记密码-发送重置链接（公开）。
     */
    ApiResponse<Void> forgotSendCode(ForgotSendCodeReq req);

    /**
     * 忘记密码-凭令牌重置（公开）。
     */
    ApiResponse<Void> forgotReset(ForgotResetReq req);
}
