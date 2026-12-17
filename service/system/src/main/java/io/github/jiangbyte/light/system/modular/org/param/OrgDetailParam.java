package io.github.jiangbyte.light.system.modular.org.param;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织详情查询（query 绑定，字段名与入参一致）。
 */
@Data
public class OrgDetailParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
