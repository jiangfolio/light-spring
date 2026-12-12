package io.github.jiangbyte.light.common.response;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

import lombok.Data;

/**
 * 批量 ID 入参：{ids}（数字字符串列表）。
 */
@Data
public class IdsReq {

    @NotEmpty(message = "缺少 ids")
    private List<String> ids;
}
