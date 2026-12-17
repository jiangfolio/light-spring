package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 角色创建入参。
 */
@Data
public class RoleCreateParam {
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @NotBlank(message = "角色编码不能为空")
    private String code;

    /**
     * 数据范围：1本人 2本部门 3本部门及以下 4指定部门 5全局
     */
    private Integer dataScope;

    private List<Long> orgIds;
    private String remark;
    private Integer status;
}
