package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 资源列表查询。
 */
@Data
@Schema(description = "资源列表查询")
public class ResourceListParam {
    @Schema(description = "parentId；JSON 为数字字符串")
    private Long parentId;
    @Schema(description = "type")
    private String type;
    @Schema(description = "name")
    private String name;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
