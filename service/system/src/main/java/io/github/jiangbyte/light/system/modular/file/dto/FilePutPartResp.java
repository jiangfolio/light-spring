package io.github.jiangbyte.light.system.modular.file.dto;

import lombok.Data;

/**
 * 直传分片响应。
 */
@Data
public class FilePutPartResp {

    /**
     * 分片号（数字字符串）
     */
    private String partNumber;

    /**
     * 分片大小（字节，数字字符串）
     */
    private String size;

    /**
     * 分片内容 SHA-256
     */
    private String sha256;
}
