package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 我的登录日志分页查询（用户名取登录态）。
 */
@Data
@Schema(description = "我的登录日志分页查询（用户名取登录态）")
public class AuditLoginMyPageParam {
    @Schema(description = "结果")
    private String result;
}
