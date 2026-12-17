package io.github.jiangbyte.light.common.response;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

import lombok.Data;

/**
 * 批量 ID 入参：{ids}（站内 List&lt;Long&gt;；JSON 数字字符串由 Jackson 反序列化）。
 */
@Data
public class IdsParam {

    @NotEmpty(message = "缺少 ids")
    private List<Long> ids;
}
