package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源树查询。
 */
@Data
public class ResourceTreeParam {
    private String name;
    private String type;
    private Integer status;
}
