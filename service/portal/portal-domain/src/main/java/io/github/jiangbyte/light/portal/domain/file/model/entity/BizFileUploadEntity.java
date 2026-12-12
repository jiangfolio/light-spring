package io.github.jiangbyte.light.portal.domain.file.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户业务文件上传会话领域实体（无持久化注解）。
 */
@Data
public class BizFileUploadEntity {

    public static final int STATUS_UPLOADING = 0;
    public static final int STATUS_COMPLETED = 1;
    public static final int STATUS_ABORTED = 2;

    private Long id;
    private String uploadId;
    private String objectKey;
    private String originalName;
    private String contentType;
    private String bizType;
    private Long bizId;
    private Integer status;
    private LocalDateTime expireAt;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
