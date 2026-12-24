package io.github.jiangbyte.light.system.api.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典项精简行。
 */
@Data
@Schema(description = "字典项精简行")
public class DictByCodeItemResult {
    @Schema(description = "label")
    private String label;
    @Schema(description = "value")
    private String value;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
}
