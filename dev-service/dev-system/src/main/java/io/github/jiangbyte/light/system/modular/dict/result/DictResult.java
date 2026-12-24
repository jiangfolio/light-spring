package io.github.jiangbyte.light.system.modular.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典行（类型与项共用）。
 */
@Data
@Schema(description = "字典行（类型与项共用）")
public class DictResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "dictCode")
    private String dictCode;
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
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
