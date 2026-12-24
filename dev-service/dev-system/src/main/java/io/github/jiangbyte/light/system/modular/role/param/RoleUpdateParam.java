package io.github.jiangbyte.light.system.modular.role.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色更新入参（仅更新传入字段）。
 */
@Data
@Schema(description = "角色更新入参（仅更新传入字段）")
public class RoleUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "name")
    private String name;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "dataScope；JSON 为数字字符串")
    private Integer dataScope;
    @Schema(description = "orgIds；JSON 为数字字符串")
    private List<Long> orgIds;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
