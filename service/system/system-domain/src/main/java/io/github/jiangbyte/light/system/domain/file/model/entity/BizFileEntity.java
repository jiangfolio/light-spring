package io.github.jiangbyte.light.system.domain.file.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户业务文件元数据领域实体（无持久化注解）。
 */
@Data
public class BizFileEntity {
    private Long id;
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
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
