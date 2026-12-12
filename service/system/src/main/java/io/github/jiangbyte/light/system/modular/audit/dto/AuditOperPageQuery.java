package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志分页查询。
 */
@Data
public class AuditOperPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String module;
    private String result;
}
