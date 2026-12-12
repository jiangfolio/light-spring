package io.github.jiangbyte.light.portal.modular.file.model;

import lombok.Data;

/**
 * 分片上传会话（落盘为 .uploads/{uploadId}/session.json，服务重启不丢）。
 */
@Data
public class UploadSession {

    /**
     * 目标对象 key（服务端生成）
     */
    private String key;

    /**
     * 声明的 Content-Type
     */
    private String contentType;

    /**
     * 分片大小（字节）
     */
    private long chunkSize;

    /**
     * 最大分片数
     */
    private long maxParts;

    /**
     * 分片上传方式（direct / signed_url）
     */
    private String uploadVia;

    /**
     * 创建时间（epoch 秒）
     */
    private long createdAt;

    /**
     * 过期时间（epoch 秒，对齐 gozero meta.ExpireAt；供磁盘 GC 判定）
     */
    private long expireAt;

    /**
     * 原始文件名（落库展示用）
     */
    private String originalName;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务关联ID
     */
    private long bizId;

    /**
     * 发起上传的用户 ID（会话归属校验用）
     */
    private long userId;
}
