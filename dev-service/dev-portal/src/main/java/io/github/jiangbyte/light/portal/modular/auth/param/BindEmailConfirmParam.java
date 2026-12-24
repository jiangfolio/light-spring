package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 绑定邮箱-确认入参。
 */
@Data
@Schema(description = "绑定邮箱-确认入参")
public class BindEmailConfirmParam {

    /**
     * 待绑定邮箱
     */
    @Schema(description = "待绑定邮箱")
    private String email;

    /**
     * 邮箱验证码（必填）
     */
    @Schema(description = "邮箱验证码（必填）")
    private String otpCode;

    /**
     * 验证码通道（预留，当前仅 email）
     */
    @Schema(description = "验证码通道（预留，当前仅 email）")
    private String channel;
}
