package io.github.jiangbyte.light.system.modular.resource.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 资源树节点（树与用户资源树共用）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "资源树节点（树与用户资源树共用）")
public class ResourceNodeResult extends ResourceResult {
    @Schema(description = "children")
    private List<ResourceNodeResult> children;
}
