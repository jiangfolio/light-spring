package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色绑定/解绑资源入参。
 */
@Data
public class RoleBindResourcesParam {
    @NotNull(message = "role_id 不能为空")
    private Long roleId;

    @NotEmpty(message = "resource_ids 不能为空")
    private List<Long> resourceIds;
}
