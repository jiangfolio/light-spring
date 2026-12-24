package io.github.jiangbyte.light.system.modular.profile.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 个人信息更新入参。
 */
@Data
@Schema(description = "个人信息更新入参")
public class ProfileUpdateParam {
    @NotBlank(message = "昵称不能为空")
    @Schema(description = "昵称")
    private String nickname;
}
