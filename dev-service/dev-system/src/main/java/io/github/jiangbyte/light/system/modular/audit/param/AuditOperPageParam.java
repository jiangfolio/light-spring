package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 操作日志分页查询。
 */
@Data
@Schema(description = "操作日志分页查询")
public class AuditOperPageParam {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "module")
    private String module;
    @Schema(description = "结果")
    private String result;
}
