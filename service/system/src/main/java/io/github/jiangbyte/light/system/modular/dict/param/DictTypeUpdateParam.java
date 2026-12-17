package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典类型更新入参（编码不可改）。
 */
@Data
public class DictTypeUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private String label;
    private Integer sort;
    private Integer status;
    private String remark;
}
