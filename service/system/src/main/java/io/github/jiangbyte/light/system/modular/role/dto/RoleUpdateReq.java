package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色更新入参（仅更新传入字段）。
 */
@Data
public class RoleUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String name;
    private String code;
    private String dataScope;
    private List<String> orgIds;
    private String remark;
    private String status;
}
