package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 我的操作日志分页查询（用户取登录态）。
 */
@Data
public class AuditOperMyPageQuery {
    private String page;
    private String page_size;
    private String module;
    private String result;
}
