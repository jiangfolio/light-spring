package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 发送邮箱登录验证码入参（公开接口）。
 */
@Data
@Schema(description = "发送邮箱登录验证码入参（公开接口）")
public class SendEmailCodeParam {

    /**
     * 目标邮箱（须已绑定账号）
     */
    @Schema(description = "目标邮箱（须已绑定账号）")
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
