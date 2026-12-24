package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 组织创建入参。
 */
@Data
@Schema(description = "组织创建入参")
public class OrgCreateParam {
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;

    @NotBlank(message = "组织名称不能为空")
    @Schema(description = "name")
    private String name;

    @NotBlank(message = "组织编码不能为空")
    @Schema(description = "业务码")
    private String code;

    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
