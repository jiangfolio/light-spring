package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户绑定/解绑角色入参。
 */
@Data
@Schema(description = "用户绑定/解绑角色入参")
public class UserBindRolesParam {
    @NotNull(message = "user_id 不能为空")
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;

    @NotEmpty(message = "role_ids 不能为空")
    @Schema(description = "roleIds；JSON 为数字字符串")
    private List<Long> roleIds;
}
