package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;

/**
 * 取消分片上传入参。
 */
@Data
public class FileUploadAbortParam {

    /**
     * 目标对象存储键
     */
    private String objectKey;

    /**
     * 上传会话 ID
     */
    private String uploadId;
}
