package io.github.jiangbyte.light.demoservice.modular.file.dto;

import lombok.Data;

/** 初始化分片上传入参。 */
@Data
public class FileUploadInitReq {

  /** 目标对象 key */
  private String key;

  /** 对象 Content-Type（可空，缺省 application/octet-stream） */
  private String contentType;
}
