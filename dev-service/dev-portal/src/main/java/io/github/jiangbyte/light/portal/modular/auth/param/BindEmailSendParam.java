package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 绑定邮箱-发送验证码入参。
 */
@Data
@Schema(description = "绑定邮箱-发送验证码入参")
public class BindEmailSendParam {

    /**
     * 待绑定邮箱
     */
    @Schema(description = "待绑定邮箱")
    private String email;

    /**
     * 图形验证码标识（必填）
     */
    @Schema(description = "图形验证码标识（必填）")
    private String captchaId;

    /**
     * 图形验证码答案（必填）
     */
    @Schema(description = "图形验证码答案（必填）")
    private String captchaCode;

    /**
     * 验证码通道（预留，当前仅 email）
     */
    @Schema(description = "验证码通道（预留，当前仅 email）")
    private String channel;
}
