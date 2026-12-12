package io.github.jiangbyte.light.system.modular.file.dto;

import lombok.Data;

/**
 * 取消分片上传入参。
 */
@Data
public class FileUploadAbortReq {

    /**
     * 目标对象存储键
     */
    private String objectKey;

    /**
     * 上传会话 ID
     */
    private String uploadId;
}
