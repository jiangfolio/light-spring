package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 组织更新入参（仅更新传入字段）。
 */
@Data
@Schema(description = "组织更新入参（仅更新传入字段）")
public class OrgUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "name")
    private String name;
    @Schema(description = "业务码")
    private String code;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
