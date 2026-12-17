package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户头像更新入参（当前登录人自己的头像）。
 */
@Data
public class UserAvatarUpdateParam {
    @NotBlank(message = "avatar 不能为空")
    private String avatar;
}
