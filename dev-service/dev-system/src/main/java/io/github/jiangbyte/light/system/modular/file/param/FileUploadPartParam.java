package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 直传分片查询参数。
 */
@Data
@Schema(description = "直传分片查询参数")
public class FileUploadPartParam {
    @Schema(description = "对象键")
    private String objectKey;
    @Schema(description = "上传 ID")
    private String uploadId;
    @Schema(description = "分片序号")
    private String partNumber;
}
