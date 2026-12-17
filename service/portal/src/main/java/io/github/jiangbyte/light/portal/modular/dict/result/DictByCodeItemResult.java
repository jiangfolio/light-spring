package io.github.jiangbyte.light.portal.modular.dict.result;

import lombok.Data;

/**
 * 字典选项条目。
 */
@Data
public class DictByCodeItemResult {

    /**
     * 项标签
     */
    private String label;

    /**
     * 项取值
     */
    private String value;

    /**
     * 排序
     */
    private Integer sort;
}
