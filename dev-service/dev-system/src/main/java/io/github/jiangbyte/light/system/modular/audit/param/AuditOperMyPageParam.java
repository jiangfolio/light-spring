package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 我的操作日志分页查询（用户取登录态）。
 */
@Data
@Schema(description = "我的操作日志分页查询（用户取登录态）")
public class AuditOperMyPageParam {
    @Schema(description = "module")
    private String module;
    @Schema(description = "结果")
    private String result;
}
