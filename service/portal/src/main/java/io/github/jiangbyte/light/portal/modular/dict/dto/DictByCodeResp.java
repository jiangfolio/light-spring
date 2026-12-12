package io.github.jiangbyte.light.portal.modular.dict.dto;

import java.util.List;

import lombok.Data;

/**
 * 按编码查询字典响应。
 */
@Data
public class DictByCodeResp {

    /**
     * 字典项列表
     */
    private List<DictByCodeItem> items;
}
