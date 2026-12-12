package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色详情查询。
 */
@Data
public class RoleDetailQuery {
    private String id;
}
