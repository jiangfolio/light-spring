package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录日志分页查询。
 */
@Data
@Schema(description = "登录日志分页查询")
public class AuditLoginPageParam {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "结果")
    private String result;
}
