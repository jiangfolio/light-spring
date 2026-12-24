package io.github.jiangbyte.light.system.api.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按编码查询响应。
 */
@Data
@Schema(description = "按编码查询响应")
public class DictByCodeResult {
    @Schema(description = "列表数据")
    private List<DictByCodeItemResult> items;
}
