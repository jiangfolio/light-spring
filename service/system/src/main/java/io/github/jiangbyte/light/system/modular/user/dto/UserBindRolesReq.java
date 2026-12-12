package io.github.jiangbyte.light.system.modular.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户绑定/解绑角色入参。
 */
@Data
public class UserBindRolesReq {
    @NotBlank(message = "user_id 不能为空")
    private String userId;

    @NotEmpty(message = "role_ids 不能为空")
    private List<String> roleIds;
}
