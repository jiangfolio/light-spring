package io.github.jiangbyte.light.system.api.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 完整性巡检查询。
 */
@Data
public class AuditIntegrityCheckQuery {
    private String limit;
}
