package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色详情查询。
 */
@Data
public class RoleDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
