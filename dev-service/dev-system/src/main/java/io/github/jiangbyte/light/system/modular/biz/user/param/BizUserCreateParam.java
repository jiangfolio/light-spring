package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户用户创建入参。
 */
@Data
@Schema(description = "门户用户创建入参")
public class BizUserCreateParam {
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;

    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
