package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 完整性巡检查询。
 */
@Data
public class AuditIntegrityCheckQuery {
    private String limit;
}
