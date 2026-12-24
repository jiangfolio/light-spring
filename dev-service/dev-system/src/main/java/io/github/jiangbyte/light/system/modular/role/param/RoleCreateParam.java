package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色创建入参。
 */
@Data
@Schema(description = "角色创建入参")
public class RoleCreateParam {
    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "name")
    private String name;

    @NotBlank(message = "角色编码不能为空")
    @Schema(description = "业务码")
    private String code;

    /**
     * 数据范围：1本人 2本部门 3本部门及以下 4指定部门 5全局
     */
    @Schema(description = "数据范围：1本人 2本部门 3本部门及以下 4指定部门 5全局；JSON 为数字字符串")
    private Integer dataScope;

    @Schema(description = "orgIds；JSON 为数字字符串")
    private List<Long> orgIds;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
