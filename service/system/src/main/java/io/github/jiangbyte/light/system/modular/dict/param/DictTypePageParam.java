package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典类型分页查询。
 */
@Data
public class DictTypePageParam {
    private Long page;
    private Long page_size;
    private String dict_code;
    private String label;
    private Integer status;
}
