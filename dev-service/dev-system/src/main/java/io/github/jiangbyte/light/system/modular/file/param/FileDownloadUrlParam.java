package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件下载地址查询参数。
 */
@Data
@Schema(description = "文件下载地址查询参数")
public class FileDownloadUrlParam {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "来源")
    private String source;
}
