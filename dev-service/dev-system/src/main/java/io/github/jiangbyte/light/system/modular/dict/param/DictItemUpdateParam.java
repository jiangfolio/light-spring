package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典项更新入参。
 */
@Data
@Schema(description = "字典项更新入参")
public class DictItemUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "label")
    private String label;
    @Schema(description = "value")
    private String value;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "remark")
    private String remark;
}
