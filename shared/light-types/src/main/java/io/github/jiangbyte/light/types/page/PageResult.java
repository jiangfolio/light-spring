package io.github.jiangbyte.light.types.page;

import java.util.Collections;
import java.util.List;

import lombok.Data;

/**
 * 分页响应（站内数值；JSON 数字字符串由全局 Jackson 写出）。
 */
@Data
public class PageResult<T> {

    private List<T> items = Collections.emptyList();
    private Long page;
    private Long pageSize;
    private Long total;

    public static <T> PageResult<T> of(List<T> items, long page, long pageSize, long total) {
        return of(items, Long.valueOf(page), Long.valueOf(pageSize), Long.valueOf(total));
    }

    public static <T> PageResult<T> of(List<T> items, Long page, Long pageSize, Long total) {
        PageResult<T> result = new PageResult<>();
        result.items = items == null ? Collections.emptyList() : items;
        result.page = page;
        result.pageSize = pageSize;
        result.total = total;
        return result;
    }

    /**
     * 替换当前页数据，保留分页元数据。
     */
    public <R> PageResult<R> withItems(List<R> items) {
        return of(items, page, pageSize, total);
    }
}
