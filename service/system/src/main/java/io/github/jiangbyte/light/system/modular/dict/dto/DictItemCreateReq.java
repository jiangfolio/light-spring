package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项创建入参。
 */
@Data
public class DictItemCreateReq {
    @NotBlank(message = "parent_id 不能为空")
    private String parentId;

    @NotBlank(message = "项标签不能为空")
    private String label;

    @NotBlank(message = "项取值不能为空")
    private String value;

    private String sort;
    private String status;
    private String remark;
}
