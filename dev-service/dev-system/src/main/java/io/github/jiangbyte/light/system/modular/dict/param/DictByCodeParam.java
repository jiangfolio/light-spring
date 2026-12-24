package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按编码查询字典项。
 */
@Data
@Schema(description = "按编码查询字典项")
public class DictByCodeParam {
    @Schema(description = "dictCode")
    private String dictCode;
}
