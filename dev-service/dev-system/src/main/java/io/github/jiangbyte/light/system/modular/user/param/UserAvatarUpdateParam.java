package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户头像更新入参（当前登录人自己的头像）。
 */
@Data
@Schema(description = "用户头像更新入参（当前登录人自己的头像）")
public class UserAvatarUpdateParam {
    @NotBlank(message = "avatar 不能为空")
    @Schema(description = "头像")
    private String avatar;
}
