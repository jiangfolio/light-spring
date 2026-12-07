package io.github.jiangbyte.light.demoservice.modular.file.dto;

import lombok.Data;

/** 获取分片上传 URL 入参。 */
@Data
public class FileUploadPartUrlReq {

  /** 目标对象 key */
  private String key;

  /** 上传会话 ID */
  private String uploadId;

  /** 分片号（数字字符串） */
  private String partNumber;

  /** 本分片预期大小（字节，数字字符串，可空） */
  private String size;

  /** 本分片预期 SHA-256（可空，预留校验字段） */
  private String chunkSha256;
}
