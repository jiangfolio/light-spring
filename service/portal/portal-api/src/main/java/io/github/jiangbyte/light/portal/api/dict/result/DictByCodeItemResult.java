package io.github.jiangbyte.light.portal.api.dict.result;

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
     * 排序（数字字符串）
     */
    private Integer sort;
}
