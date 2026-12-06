package com.jiangbyte.light.demoservice.modular.file.model;

import lombok.Data;

/** 分片上传会话（落盘为 .uploads/{uploadId}/session.json，服务重启不丢）。 */
@Data
public class UploadSession {

  /** 目标对象 key */
  private String key;

  /** 声明的 Content-Type */
  private String contentType;

  /** 分片大小（字节） */
  private long chunkSize;

  /** 最大分片数 */
  private long maxParts;

  /** 分片上传方式（direct / signed_url） */
  private String uploadVia;

  /** 创建时间（epoch 秒） */
  private long createdAt;
}
