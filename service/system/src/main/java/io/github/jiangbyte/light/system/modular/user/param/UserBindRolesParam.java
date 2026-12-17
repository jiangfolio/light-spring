package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户绑定/解绑角色入参。
 */
@Data
public class UserBindRolesParam {
    @NotNull(message = "user_id 不能为空")
    private Long userId;

    @NotEmpty(message = "role_ids 不能为空")
    private List<Long> roleIds;
}
