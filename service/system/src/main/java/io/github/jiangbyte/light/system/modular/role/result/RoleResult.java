package io.github.jiangbyte.light.system.modular.role.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色行。
 */
@Data
public class RoleResult {
    private Long id;
    private String name;
    private String code;
    private String dataScope;
    private List<Long> orgIds;
    private List<Long> resourceIds;
    private String remark;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
