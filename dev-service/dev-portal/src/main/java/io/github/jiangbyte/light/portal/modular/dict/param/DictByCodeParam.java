package io.github.jiangbyte.light.portal.modular.dict.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按编码查询字典项。
 */
@Data
@Schema(description = "按编码查询字典项")
public class DictByCodeParam {
    @Schema(description = "字典编码")
    private String dictCode;
}
