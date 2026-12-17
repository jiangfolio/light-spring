package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色分页查询。
 */
@Data
public class RolePageParam {
    private Long page;
    private Long page_size;
    private String name;
    private String code;
    private Integer status;
}
