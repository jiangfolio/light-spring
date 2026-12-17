package io.github.jiangbyte.light.system.modular.dict.result;

import lombok.Data;

/**
 * 字典项精简行。
 */
@Data
public class DictByCodeItemResult {
    private String label;
    private String value;
    private Integer sort;
}
