package io.github.jiangbyte.light.system.modular.resource.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源列表查询。
 */
@Data
public class ResourceListQuery {
    private String parent_id;
    private String type;
    private String name;
    private String status;
}
