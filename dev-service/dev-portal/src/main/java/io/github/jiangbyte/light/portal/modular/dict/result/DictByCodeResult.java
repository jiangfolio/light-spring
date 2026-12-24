package io.github.jiangbyte.light.portal.modular.dict.result;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按编码查询字典响应。
 */
@Data
@Schema(description = "按编码查询字典响应")
public class DictByCodeResult {

    /**
     * 字典项列表
     */
    @Schema(description = "字典项列表")
    private List<DictByCodeItemResult> items;
}
