package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典项分页查询。
 */
@Data
@Schema(description = "字典项分页查询")
public class DictItemPageParam {
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "label")
    private String label;
    @Schema(description = "value")
    private String value;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
