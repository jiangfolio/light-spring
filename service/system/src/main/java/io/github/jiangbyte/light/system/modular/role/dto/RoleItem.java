package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色行。
 */
@Data
public class RoleItem {
    private String id;
    private String name;
    private String code;
    private String dataScope;
    private List<String> orgIds;
    private List<String> resourceIds;
    private String remark;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
