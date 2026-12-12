package io.github.jiangbyte.light.system.modular.resource.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源分页查询。
 */
@Data
public class ResourcePageQuery {
    private String page;
    private String page_size;
    private String name;
    private String type;
    private String parent_id;
    private String status;
}
