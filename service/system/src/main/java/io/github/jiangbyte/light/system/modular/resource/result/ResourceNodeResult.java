package io.github.jiangbyte.light.system.modular.resource.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源树节点（树与用户资源树共用）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ResourceNodeResult extends ResourceResult {
    private List<ResourceNodeResult> children;
}
