package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;

/**
 * 完成分片上传入参。
 */
@Data
public class FileUploadCompleteParam {

    /**
     * 目标对象存储键
     */
    private String objectKey;

    /**
     * 上传会话 ID
     */
    private String uploadId;

    /**
     * 客户端计算的 Merkle SHA-256（可空，提供时参与校验）
     */
    private String merkleSha256;

    /**
     * 客户端声明的分片顺序（可空，缺省按全部已上传分片升序合并）
     */
    private java.util.List<FileUploadCompletePartParam> parts;
}
