package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 完整性巡检响应。
 */
@Data
@Schema(description = "完整性巡检响应")
public class AuditIntegrityCheckResult {
    /**
     * 1 通过，0 异常
     */
    @Schema(description = "1 通过，0 异常")
    private String loginOk;

    @Schema(description = "operOk")
    private String operOk;
    @Schema(description = "loginChecked")
    private String loginChecked;
    @Schema(description = "operChecked")
    private String operChecked;
    @Schema(description = "提示信息")
    private String message;
}
