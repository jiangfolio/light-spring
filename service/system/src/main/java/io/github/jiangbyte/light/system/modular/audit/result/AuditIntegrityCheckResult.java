package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 完整性巡检响应。
 */
@Data
public class AuditIntegrityCheckResult {
    /**
     * 1 通过，0 异常
     */
    private String loginOk;

    private String operOk;
    private String loginChecked;
    private String operChecked;
    private String message;
}
