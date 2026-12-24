package io.github.jiangbyte.light.system.modular.config.result;

import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公开配置响应。
 */
@Data
@Schema(description = "公开配置响应")
public class ConfigPublicResult {
    @Schema(description = "列表数据")
    private List<ConfigPublicItemResult> items;
}
