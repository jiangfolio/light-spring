package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源列表查询。
 */
@Data
public class ResourceListParam {
    private Long parent_id;
    private String type;
    private String name;
    private Integer status;
}
