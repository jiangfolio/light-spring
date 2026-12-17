package io.github.jiangbyte.light.system.modular.file.result;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 文件元数据出参（管理端列表/详情）。
 */
@Data
public class FileResult {

    private Long id;
    private String source;
    private String objectKey;
    private String originalName;
    private String contentType;
    private Long sizeBytes;
    private String merkleSha256;
    private Integer chunkCount;
    private String provider;
    private String accessMode;
    private String bizType;
    private Long bizId;
    private String url;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
