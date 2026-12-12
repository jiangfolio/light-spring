package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典行（类型与项共用）。
 */
@Data
public class DictInfo {
    private String id;
    private String parentId;
    private String dictCode;
    private String label;
    private String value;
    private String sort;
    private String status;
    private String remark;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
