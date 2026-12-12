package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 我的登录日志分页查询（用户名取登录态）。
 */
@Data
public class AuditLoginMyPageQuery {
    private String page;
    private String page_size;
    private String result;
}
