package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录日志行。
 */
@Data
@Schema(description = "登录日志行")
public class AuditLoginResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "userAgent")
    private String userAgent;
    @Schema(description = "结果")
    private String result;
    @Schema(description = "resultName")
    private String resultName;
    @Schema(description = "提示信息")
    private String message;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
