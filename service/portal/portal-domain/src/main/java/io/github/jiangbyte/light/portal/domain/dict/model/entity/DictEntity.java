package io.github.jiangbyte.light.portal.domain.dict.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 字典领域实体（类型与项同表）。
 */
@Data
public class DictEntity {
    private Long id;
    private Long parentId;
    private String dictCode;
    private String label;
    private String value;
    private Integer sort;
    private Integer status;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
