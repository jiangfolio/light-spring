package io.github.jiangbyte.light.system.modular.resource.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源详情查询。
 */
@Data
public class ResourceDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
