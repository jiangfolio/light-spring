package io.github.jiangbyte.light.portal.modular.file.result;

import lombok.Data;

/**
 * 初始化分片上传响应。
 */
@Data
public class FileUploadInitResult {

    /**
     * 上传会话 ID
     */
    private String uploadId;

    /**
     * 服务端生成的对象存储键
     */
    private String objectKey;

    /**
     * 存储提供方（local）
     */
    private String provider;

    /**
     * 对象访问模式（public）
     */
    private String accessMode;

    /**
     * 标准分片大小（字节，数字字符串）
     */
    private String chunkSize;

    /**
     * 最大分片数（数字字符串）
     */
    private String maxParts;

    /**
     * 分片上传方式（direct / signed_url）
     */
    private String uploadVia;

    /**
     * 对象公开访问 URL
     */
    private String publicUrl;
}
