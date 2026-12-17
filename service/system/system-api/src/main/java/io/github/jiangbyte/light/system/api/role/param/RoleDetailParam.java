package io.github.jiangbyte.light.system.api.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色详情查询。
 */
@Data
public class RoleDetailParam {
    private Long id;
}
