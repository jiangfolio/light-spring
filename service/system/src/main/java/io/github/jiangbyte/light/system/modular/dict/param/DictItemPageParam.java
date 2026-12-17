package io.github.jiangbyte.light.system.modular.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项分页查询。
 */
@Data
public class DictItemPageParam {
    private Long page;
    private Long page_size;
    private Long parent_id;
    private String label;
    private String value;
    private Integer status;
}
