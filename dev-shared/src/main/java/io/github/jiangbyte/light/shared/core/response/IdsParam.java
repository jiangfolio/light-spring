package io.github.jiangbyte.light.shared.core.response;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 批量 ID 入参：{ids}（站内 List&lt;Long&gt;；JSON 数字字符串由 Jackson 反序列化）。
 */
@Data
@Schema(description = "批量 ID 入参：{ids}（站内 List&lt;Long&gt;；JSON 数字字符串由 Jackson 反序列化）")
public class IdsParam {

    @NotEmpty(message = "缺少 ids")
    @Schema(description = "主键列表；JSON 为数字字符串")
    private List<Long> ids;
}
