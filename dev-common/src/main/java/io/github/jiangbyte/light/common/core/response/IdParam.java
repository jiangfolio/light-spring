package io.github.jiangbyte.light.common.core.response;

import jakarta.validation.constraints.NotNull;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 通用主键入参，供 detail / 单资源操作等仅需 id 的接口复用。
 */
@Data
@Schema(description = "通用主键入参，供 detail / 单资源操作等仅需 id 的接口复用")
public class IdParam {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
}
