package io.github.jiangbyte.light.system.modular.config.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 配置行。
 */
@Data
@Schema(description = "配置行")
public class ConfigResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "configKey")
    private String configKey;
    @Schema(description = "configValue")
    private String configValue;
    @Schema(description = "valueType")
    private String valueType;
    @Schema(description = "groupName")
    private String groupName;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
