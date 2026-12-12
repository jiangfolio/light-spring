package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色分页查询。
 */
@Data
public class RolePageQuery {
    private String page;
    private String page_size;
    private String name;
    private String code;
    private String status;
}
