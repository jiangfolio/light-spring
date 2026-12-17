package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户更新入参（仅更新传入字段）。
 */
@Data
public class UserUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private Long orgId;
    private String nickname;
    private String password;
    private Integer status;
}
