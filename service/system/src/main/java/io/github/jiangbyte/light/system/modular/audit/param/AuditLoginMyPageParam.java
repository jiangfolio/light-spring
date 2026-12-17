package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 我的登录日志分页查询（用户名取登录态）。
 */
@Data
public class AuditLoginMyPageParam {
    private Long page;
    private Long page_size;
    private Integer result;
}
