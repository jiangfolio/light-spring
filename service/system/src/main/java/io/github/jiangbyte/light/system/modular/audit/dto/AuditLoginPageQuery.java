package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志分页查询。
 */
@Data
public class AuditLoginPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String result;
}
