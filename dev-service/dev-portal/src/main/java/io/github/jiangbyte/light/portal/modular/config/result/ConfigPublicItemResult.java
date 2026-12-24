package io.github.jiangbyte.light.portal.modular.config.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公开配置条目。
 */
@Data
@Schema(description = "公开配置条目")
public class ConfigPublicItemResult {

    /**
     * 配置键
     */
    @Schema(description = "配置键")
    private String configKey;

    /**
     * 配置值（原样字符串）
     */
    @Schema(description = "配置值（原样字符串）")
    private String configValue;
}
