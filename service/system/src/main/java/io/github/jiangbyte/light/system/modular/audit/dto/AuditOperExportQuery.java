package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志导出查询。
 */
@Data
public class AuditOperExportQuery {
    private String username;
    private String module;
    private String result;
    private String created_from;
    private String created_to;
}
