package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 资源分页查询。
 */
@Data
@Schema(description = "资源分页查询")
public class ResourcePageParam {
    @Schema(description = "name")
    private String name;
    @Schema(description = "type")
    private String type;
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
