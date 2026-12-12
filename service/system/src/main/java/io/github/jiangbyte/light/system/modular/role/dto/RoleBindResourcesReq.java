package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色绑定/解绑资源入参。
 */
@Data
public class RoleBindResourcesReq {
    @NotBlank(message = "role_id 不能为空")
    private String roleId;

    @NotEmpty(message = "resource_ids 不能为空")
    private List<String> resourceIds;
}
