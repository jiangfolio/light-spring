package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 操作日志行。
 */
@Data
@Schema(description = "操作日志行")
public class AuditOperResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "module")
    private String module;
    @Schema(description = "action")
    private String action;
    @Schema(description = "method")
    private String method;
    @Schema(description = "path")
    private String path;
    @Schema(description = "reqBody")
    private String reqBody;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "latencyMs")
    private String latencyMs;
    @Schema(description = "结果")
    private String result;
    @Schema(description = "resultName")
    private String resultName;
    @Schema(description = "提示信息")
    private String message;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
