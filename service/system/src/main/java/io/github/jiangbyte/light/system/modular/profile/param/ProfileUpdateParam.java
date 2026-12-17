package io.github.jiangbyte.light.system.modular.profile.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 个人信息更新入参。
 */
@Data
public class ProfileUpdateParam {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
}
