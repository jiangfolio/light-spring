package io.github.jiangbyte.light.system.modular.file.result;

import lombok.Data;

/**
 * 完成分片上传响应。
 */
@Data
public class FileUploadCompleteResult {

    /**
     * 文件元数据记录 ID（biz_file，数字字符串）
     */
    private Long id;

    /**
     * 对象存储键
     */
    private String objectKey;

    /**
     * 文件大小（字节，数字字符串）
     */
    private String size;

    /**
     * 内容 Merkle SHA-256
     */
    private String merkleSha256;

    /**
     * 分片数量（数字字符串）
     */
    private Integer chunkCount;

    /**
     * 对象公开访问 URL
     */
    private String url;
}
