package io.github.jiangbyte.light.system.modular.file.param;

import lombok.Data;

/**
 * 初始化分片上传入参：object_key 由服务端生成，客户端只声明业务信息。
 */
@Data
public class FileUploadInitParam {

    /**
     * 原始文件名（必填，用于展示与落库）
     */
    private String originalName;

    /**
     * 对象 Content-Type（可空，缺省 application/octet-stream）
     */
    private String contentType;

    /**
     * 业务类型（可空，缺省 file；用于 object_key 分级与检索）
     */
    private String bizType;

    /**
     * 业务关联ID（可空，数字字符串）
     */
    private Long bizId;
}
