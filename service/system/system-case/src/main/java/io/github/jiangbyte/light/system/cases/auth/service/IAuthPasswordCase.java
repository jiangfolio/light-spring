package io.github.jiangbyte.light.system.cases.auth.service;

import io.github.jiangbyte.light.system.api.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.api.auth.param.ForgotSendCodeParam;

/**
 * 密码安全用例契约：修改密码与忘记密码重置。
 */
public interface IAuthPasswordCase {

    /**
     * 修改密码：校验旧密码、策略与历史，更新哈希并落历史。
     */
    void change(ChangePasswordParam req);

    /**
     * 忘记密码-发送重置链接（公开）：不暴露邮箱是否注册。
     */
    void forgotSendCode(ForgotSendCodeParam req);

    /**
     * 忘记密码-重置（公开）：令牌一次性原子消费（GETDEL）。
     */
    void forgotReset(ForgotResetParam req);
}
