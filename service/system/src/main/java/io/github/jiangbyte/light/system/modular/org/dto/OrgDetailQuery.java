package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 组织详情查询（query 绑定，字段名与入参一致）。
 */
@Data
public class OrgDetailQuery {
    private String id;
}
