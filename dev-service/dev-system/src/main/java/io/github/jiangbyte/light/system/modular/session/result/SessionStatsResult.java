package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话统计响应。
 */
@Data
@Schema(description = "会话统计响应")
public class SessionStatsResult {
    @Schema(description = "onlineTotal")
    private String onlineTotal;
    @Schema(description = "issuedTotal")
    private String issuedTotal;
    @Schema(description = "issued1h")
    private String issued1h;
    @Schema(description = "adminOnline")
    private String adminOnline;
    @Schema(description = "portalOnline")
    private String portalOnline;
    @Schema(description = "adminRatioPct")
    private String adminRatioPct;
    @Schema(description = "portalRatioPct")
    private String portalRatioPct;
}
