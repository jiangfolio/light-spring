package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色绑定/解绑资源入参。
 */
@Data
@Schema(description = "角色绑定/解绑资源入参")
public class RoleBindResourcesParam {
    @NotNull(message = "role_id 不能为空")
    @Schema(description = "角色 ID；JSON 为数字字符串")
    private Long roleId;

    @NotEmpty(message = "resource_ids 不能为空")
    @Schema(description = "resourceIds；JSON 为数字字符串")
    private List<Long> resourceIds;
}
