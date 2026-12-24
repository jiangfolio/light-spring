package io.github.jiangbyte.light.portal.modular.config.result;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公开配置响应。
 */
@Data
@Schema(description = "公开配置响应")
public class ConfigPublicResult {

    /**
     * 配置条目列表
     */
    @Schema(description = "配置条目列表")
    private List<ConfigPublicItemResult> items;
}
