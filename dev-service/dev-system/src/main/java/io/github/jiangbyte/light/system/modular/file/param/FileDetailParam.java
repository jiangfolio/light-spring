package io.github.jiangbyte.light.system.modular.file.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 管理端文件详情查询。
 */
@Data
@Schema(description = "管理端文件详情查询")
public class FileDetailParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "source")
    private String source;
}