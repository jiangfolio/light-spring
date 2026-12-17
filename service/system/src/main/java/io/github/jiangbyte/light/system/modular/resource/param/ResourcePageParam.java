package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源分页查询。
 */
@Data
public class ResourcePageParam {
    private Long page;
    private Long page_size;
    private String name;
    private String type;
    private Long parent_id;
    private Integer status;
}
