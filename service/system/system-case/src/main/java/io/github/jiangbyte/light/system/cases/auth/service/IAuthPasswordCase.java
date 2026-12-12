package io.github.jiangbyte.light.system.cases.auth.service;

import io.github.jiangbyte.light.system.api.auth.dto.ChangePasswordReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotResetReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotSendCodeReq;

/**
 * 密码安全用例契约：修改密码与忘记密码重置。
 */
public interface IAuthPasswordCase {

    /**
     * 修改密码：校验旧密码、策略与历史，更新哈希并落历史。
     */
    void change(ChangePasswordReq req);

    /**
     * 忘记密码-发送重置链接（公开）：不暴露邮箱是否注册。
     */
    void forgotSendCode(ForgotSendCodeReq req);

    /**
     * 忘记密码-重置（公开）：令牌一次性原子消费（GETDEL）。
     */
    void forgotReset(ForgotResetReq req);
}
