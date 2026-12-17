package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 完整性巡检查询。
 */
@Data
public class AuditIntegrityCheckParam {
    private Integer limit;
}
