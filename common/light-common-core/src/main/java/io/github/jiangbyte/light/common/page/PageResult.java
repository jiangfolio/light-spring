package io.github.jiangbyte.light.common.page;

import java.util.Collections;
import java.util.List;

import lombok.Data;

/**
 * 分页响应（字段以数字字符串对外）。
 */
@Data
public class PageResult<T> {

    private List<T> items = Collections.emptyList();
    private String page;
    private String pageSize;
    private String total;

    public static <T> PageResult<T> of(List<T> items, long page, long pageSize, long total) {
        PageResult<T> result = new PageResult<>();
        result.items = items == null ? Collections.emptyList() : items;
        result.page = String.valueOf(page);
        result.pageSize = String.valueOf(pageSize);
        result.total = String.valueOf(total);
        return result;
    }
}
