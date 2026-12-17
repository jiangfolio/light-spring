package io.github.jiangbyte.light.portal.api.auth;

import io.github.jiangbyte.light.portal.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.api.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户密码接口契约：修改密码与忘记密码流程。
 */
public interface IAuthPasswordApi {

    /**
     * 修改密码。
     */
    ApiResponse<Void> change(ChangePasswordParam req);

    /**
     * 忘记密码-发送重置链接（公开）。
     */
    ApiResponse<Void> forgotSendCode(ForgotSendCodeParam req);

    /**
     * 忘记密码-凭令牌重置（公开）。
     */
    ApiResponse<Void> forgotReset(ForgotResetParam req);
}
