package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 完整性巡检查询。
 */
@Data
@Schema(description = "完整性巡检查询")
public class AuditIntegrityCheckParam {
    @Schema(description = "limit；JSON 为数字字符串")
    private Integer limit;
}
