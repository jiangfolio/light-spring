package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 管理端文件分页查询。
 */
@Data
@Schema(description = "管理端文件分页查询")
public class FilePageParam {
    @Schema(description = "source")
    private String source;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "bizType")
    private String bizType;
}
