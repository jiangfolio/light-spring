package io.github.jiangbyte.light.system.modular.dict.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典行（类型与项共用）。
 */
@Data
public class DictResult {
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
