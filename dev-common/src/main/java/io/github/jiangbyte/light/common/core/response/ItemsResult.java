package io.github.jiangbyte.light.common.core.response;

import java.util.Collections;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 列表/树出站包装。
 */
@Data
@Schema(description = "列表/树出站包装")
public class ItemsResult<T> {

    @Schema(description = "列表数据")
    private List<T> items = Collections.emptyList();

    /**
     * 包装列表；null 当空列表。
     */
    public static <T> ItemsResult<T> of(List<T> items) {
        ItemsResult<T> result = new ItemsResult<>();
        result.items = items == null ? Collections.emptyList() : items;
        return result;
    }
}
