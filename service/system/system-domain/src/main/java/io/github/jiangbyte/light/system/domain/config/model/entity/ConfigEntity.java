package io.github.jiangbyte.light.system.domain.config.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统配置领域实体（无持久化注解）。
 */
@Data
public class ConfigEntity {
    private Long id;
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
    private String remark;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
