package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;

/**
 * 二次确认响应。
 */
@Data
public class ReauthResult {

    /**
     * 短期二次确认票据（敏感操作请求头携带）
     */
    private String reauthTicket;
}
