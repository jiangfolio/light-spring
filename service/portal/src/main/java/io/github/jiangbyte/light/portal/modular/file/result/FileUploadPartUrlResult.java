package io.github.jiangbyte.light.portal.modular.file.result;

import java.util.Map;

import lombok.Data;

/**
 * 获取分片上传 URL 响应。
 */
@Data
public class FileUploadPartUrlResult {

    /**
     * 带签名的分片上传 URL（PUT 方式）
     */
    private String uploadUrl;

    /**
     * 上传时建议携带的请求头
     */
    private Map<String, String> headers;

    /**
     * URL 过期时间（epoch 秒，数字字符串）
     */
    private String expiresAt;
}
