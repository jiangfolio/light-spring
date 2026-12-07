package io.github.jiangbyte.light.demoservice.modular.file.model;

import lombok.Data;

/** 分片上传会话（落盘为 .uploads/{uploadId}/session.json，服务重启不丢）。 */
@Data
public class UploadSession {

  /** 会话状态：0 上传中（与 system/portal 枚举对齐） */
  public static final int STATUS_UPLOADING = 0;

  /** 会话状态：1 已完成 */
  public static final int STATUS_COMPLETED = 1;

  /** 会话状态：2 已中止 */
  public static final int STATUS_ABORTED = 2;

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

  /** 过期时间（epoch 秒，对齐 gozero meta.ExpireAt；供磁盘 GC 判定） */
  private long expireAt;

  /** 0上传中 1已完成 2已中止；缺省按上传中兼容旧会话 */
  private Integer status;
}
