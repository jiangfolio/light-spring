package io.github.jiangbyte.light.demoservice.modular.file.dto;

import lombok.Data;

/** 完成分片上传入参中的单个分片声明。 */
@Data
public class FileUploadCompletePart {

  /** 分片号（数字字符串） */
  private String partNumber;

  /** 客户端计算的分片 SHA-256（可空，提供时参与校验） */
  private String sha256;
}
