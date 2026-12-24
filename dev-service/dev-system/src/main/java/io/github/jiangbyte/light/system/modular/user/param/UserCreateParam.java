package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户创建入参。
 */
@Data
@Schema(description = "用户创建入参")
public class UserCreateParam {
    @NotNull(message = "所属组织不能为空")
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;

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
