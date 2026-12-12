package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典项分页查询。
 */
@Data
public class DictItemPageQuery {
    private String page;
    private String page_size;
    private String parent_id;
    private String label;
    private String value;
    private String status;
}
