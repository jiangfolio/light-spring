package io.github.jiangbyte.light.system.api.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 管理端文件详情查询。
 */
@Data
@Schema(description = "管理端文件详情查询")
public class FileDetailParam {
    @Schema(description = "主键")
    private String id;
    @Schema(description = "source")
    private String source;
}
