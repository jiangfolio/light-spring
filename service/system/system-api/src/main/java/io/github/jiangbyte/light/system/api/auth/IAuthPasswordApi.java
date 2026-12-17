package io.github.jiangbyte.light.system.api.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotSendCodeParam;

/**
 * 密码接口契约：修改密码与忘记密码流程。
 */
public interface IAuthPasswordApi {

    /**
     * 修改密码。
     */
    ApiResponse<Void> change(ChangePasswordParam req);

    /**
     * 忘记密码-重置（公开）。
     */
    ApiResponse<Void> forgotReset(ForgotResetParam req);

    /**
     * 忘记密码-发送验证码（公开）。
     */
    ApiResponse<Void> forgotSendCode(ForgotSendCodeParam req);
}
