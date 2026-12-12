package io.github.jiangbyte.light.common.response;

import java.util.Collections;
import java.util.List;

import lombok.Data;

/**
 * 列表/树出站包装（对齐 gozero {@code Items []T `json:"items"`}）。
 */
@Data
public class ItemsResp<T> {

    private List<T> items = Collections.emptyList();

    /**
     * 包装列表；null 当空列表。
     */
    public static <T> ItemsResp<T> of(List<T> items) {
        ItemsResp<T> resp = new ItemsResp<>();
        resp.items = items == null ? Collections.emptyList() : items;
        return resp;
    }
}
