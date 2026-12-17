package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 我的操作日志分页查询（用户取登录态）。
 */
@Data
public class AuditOperMyPageParam {
    private Long page;
    private Long page_size;
    private String module;
    private Integer result;
}
