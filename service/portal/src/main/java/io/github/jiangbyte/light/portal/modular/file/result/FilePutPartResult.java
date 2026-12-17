package io.github.jiangbyte.light.portal.modular.file.result;

import lombok.Data;

/**
 * 直传分片响应。
 */
@Data
public class FilePutPartResult {

    /**
     * 分片号（数字字符串）
     */
    private Long partNumber;

    /**
     * 分片大小（字节，数字字符串）
     */
    private String size;

    /**
     * 分片内容 SHA-256
     */
    private String sha256;
}
