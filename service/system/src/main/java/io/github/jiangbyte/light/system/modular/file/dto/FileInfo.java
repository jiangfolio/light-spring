package io.github.jiangbyte.light.system.modular.file.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 文件元数据出参（管理端列表/详情）。
 */
@Data
public class FileInfo {

    private String id;
    private String source;
    private String objectKey;
    private String originalName;
    private String contentType;
    private String sizeBytes;
    private String merkleSha256;
    private String chunkCount;
    private String provider;
    private String accessMode;
    private String bizType;
    private String bizId;
    private String url;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
