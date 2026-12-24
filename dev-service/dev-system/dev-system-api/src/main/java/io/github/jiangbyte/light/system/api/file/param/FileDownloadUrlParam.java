package io.github.jiangbyte.light.system.api.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件下载地址查询参数。
 */
@Data
@Schema(description = "文件下载地址查询参数")
public class FileDownloadUrlParam {
    @Schema(description = "主键")
    private String id;
    @Schema(description = "来源")
    private String source;
}
