package io.github.jiangbyte.light.demoservice.modular.file.dto;

import lombok.Data;

/** 取消分片上传入参。 */
@Data
public class FileUploadAbortReq {

  /** 目标对象 key */
  private String key;

  /** 上传会话 ID */
  private String uploadId;
}
