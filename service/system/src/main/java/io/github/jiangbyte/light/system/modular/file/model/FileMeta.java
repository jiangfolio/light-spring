package io.github.jiangbyte.light.system.modular.file.model;

import lombok.Data;

/**
 * 对象元信息 sidecar（随对象落盘的 JSON 元数据，服务重启不丢）。
 */
@Data
public class FileMeta {

    /**
     * 对象 key
     */
    private String key;

    /**
     * 文件大小（字节）
     */
    private long size;

    /**
     * 分片合并后的 Merkle SHA-256
     */
    private String merkleSha256;

    /**
     * 分片数量
     */
    private int chunkCount;

    /**
     * 上传时声明的 Content-Type
     */
    private String contentType;

    /**
     * 来源分片上传会话 ID
     */
    private String uploadId;

    /**
     * 完成时间（epoch 秒）
     */
    private long completedAt;
}
