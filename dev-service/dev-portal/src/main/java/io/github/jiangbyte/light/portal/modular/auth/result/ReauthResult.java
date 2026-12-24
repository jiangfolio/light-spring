package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 二次确认响应。
 */
@Data
@Schema(description = "二次确认响应")
public class ReauthResult {

    /**
     * 短期二次确认票据（敏感操作请求头携带）
     */
    @Schema(description = "短期二次确认票据（敏感操作请求头携带）")
    private String reauthTicket;
}
