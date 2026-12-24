package io.github.jiangbyte.light.system.api.config.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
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
