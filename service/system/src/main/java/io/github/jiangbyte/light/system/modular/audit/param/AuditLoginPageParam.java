package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志分页查询。
 */
@Data
public class AuditLoginPageParam {
    private Long page;
    private Long page_size;
    private String username;
    private Integer result;
}
