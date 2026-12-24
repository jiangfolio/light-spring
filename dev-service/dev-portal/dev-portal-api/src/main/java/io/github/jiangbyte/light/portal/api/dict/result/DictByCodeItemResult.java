package io.github.jiangbyte.light.portal.api.dict.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典选项条目。
 */
@Data
@Schema(description = "字典选项条目")
public class DictByCodeItemResult {

    /**
     * 项标签
     */
    @Schema(description = "项标签")
    private String label;

    /**
     * 项取值
     */
    @Schema(description = "项取值")
    private String value;

    /**
     * 排序（数字字符串）
     */
    @Schema(description = "排序（数字字符串）")
    private Integer sort;
}
