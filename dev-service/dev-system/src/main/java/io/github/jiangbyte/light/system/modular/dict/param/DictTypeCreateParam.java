package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典类型创建入参。
 */
@Data
@Schema(description = "字典类型创建入参")
public class DictTypeCreateParam {
    @NotBlank(message = "字典编码不能为空")
    @Schema(description = "dictCode")
    private String dictCode;

    @NotBlank(message = "字典名称不能为空")
    @Schema(description = "label")
    private String label;

    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "remark")
    private String remark;
}
