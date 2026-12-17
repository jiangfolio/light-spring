package io.github.jiangbyte.light.system.modular.file.result;

import lombok.Data;

/**
 * 文件元信息响应体。
 */
@Data
public class FileHeadResult {

    /**
     * 对象 key
     */
    private String key;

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
     * 公开访问 URL
     */
    private String publicUrl;
}
