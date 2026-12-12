package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典类型分页查询。
 */
@Data
public class DictTypePageQuery {
    private String page;
    private String page_size;
    private String dict_code;
    private String label;
    private String status;
}
