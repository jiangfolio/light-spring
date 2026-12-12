package io.github.jiangbyte.light.portal.domain.config.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统配置领域实体（只读视图）。
 */
@Data
public class ConfigEntity {
    private Long id;
    private String configKey;
    private String configValue;
    private String groupName;
    private Integer status;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
