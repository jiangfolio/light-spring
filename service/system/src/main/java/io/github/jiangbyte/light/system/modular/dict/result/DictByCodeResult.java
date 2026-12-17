package io.github.jiangbyte.light.system.modular.dict.result;

import java.util.List;

import lombok.Data;

/**
 * 按编码查询响应。
 */
@Data
public class DictByCodeResult {
    private List<DictByCodeItemResult> items;
}
