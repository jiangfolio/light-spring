package io.github.jiangbyte.light.common.response;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

/**
 * 通用主键入参，供 detail / 单资源操作等仅需 id 的接口复用。
 */
@Data
public class IdParam {

    @NotNull(message = "主键不能为空")
    private Long id;
}
