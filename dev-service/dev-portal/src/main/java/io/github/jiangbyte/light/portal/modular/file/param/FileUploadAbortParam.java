package io.github.jiangbyte.light.portal.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取消分片上传入参。
 */
@Data
@Schema(description = "取消分片上传入参")
public class FileUploadAbortParam {

    /**
     * 目标对象存储键
     */
    @Schema(description = "目标对象存储键")
    private String objectKey;

    /**
     * 上传会话 ID
     */
    @Schema(description = "上传会话 ID")
    private String uploadId;
}
