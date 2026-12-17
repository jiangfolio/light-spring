package io.github.jiangbyte.light.portal.modular.dict.result;

import java.util.List;

import lombok.Data;

/**
 * 按编码查询字典响应。
 */
@Data
public class DictByCodeResult {

    /**
     * 字典项列表
     */
    private List<DictByCodeItemResult> items;
}
