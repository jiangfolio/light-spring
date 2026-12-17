package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色更新入参（仅更新传入字段）。
 */
@Data
public class RoleUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private String name;
    private String code;
    private Integer dataScope;
    private List<Long> orgIds;
    private String remark;
    private Integer status;
}
