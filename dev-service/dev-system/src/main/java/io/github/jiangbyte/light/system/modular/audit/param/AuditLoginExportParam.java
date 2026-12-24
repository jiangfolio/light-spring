package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录日志导出查询（时间半开区间 [from, to)）。
 */
@Data
@Schema(description = "登录日志导出查询（时间半开区间 [from, to)）")
public class AuditLoginExportParam {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "结果")
    private String result;
    @Schema(description = "createdFrom")
    private String createdFrom;
    @Schema(description = "createdTo")
    private String createdTo;
}
