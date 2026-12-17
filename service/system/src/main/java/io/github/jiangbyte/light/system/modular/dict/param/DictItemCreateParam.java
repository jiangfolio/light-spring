package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项创建入参。
 */
@Data
public class DictItemCreateParam {
    @NotNull(message = "parent_id 不能为空")
    private Long parentId;

    @NotBlank(message = "项标签不能为空")
    private String label;

    @NotBlank(message = "项取值不能为空")
    private String value;

    private Integer sort;
    private Integer status;
    private String remark;
}
