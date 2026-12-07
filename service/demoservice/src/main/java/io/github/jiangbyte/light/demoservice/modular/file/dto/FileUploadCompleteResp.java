package io.github.jiangbyte.light.demoservice.modular.file.dto;

import lombok.Data;

/** 完成分片上传响应。 */
@Data
public class FileUploadCompleteResp {

  /** 对象 key */
  private String key;

  /** 文件大小（字节，数字字符串） */
  private String size;

  /** 内容 Merkle SHA-256 */
  private String merkleSha256;

  /** 分片数量（数字字符串） */
  private String chunkCount;

  /** 对象公开访问 URL */
  private String publicUrl;
}
