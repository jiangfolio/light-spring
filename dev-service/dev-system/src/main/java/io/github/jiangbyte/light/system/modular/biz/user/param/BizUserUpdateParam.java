package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户用户更新入参（仅更新传入字段）。
 */
@Data
@Schema(description = "门户用户更新入参（仅更新传入字段）")
public class BizUserUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "密码")
    private String password;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
