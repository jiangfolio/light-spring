package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志分页查询。
 */
@Data
public class AuditOperPageParam {
    private String username;
    private String module;
    private Integer result;
}
