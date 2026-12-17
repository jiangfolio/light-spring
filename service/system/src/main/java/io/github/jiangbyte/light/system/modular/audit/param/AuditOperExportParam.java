package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志导出查询。
 */
@Data
public class AuditOperExportParam {
    private String username;
    private String module;
    private Integer result;
    private String created_from;
    private String created_to;
}
