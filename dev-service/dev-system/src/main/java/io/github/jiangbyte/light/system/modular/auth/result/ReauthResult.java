package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 二次确认响应。
 */
@Data
@Schema(description = "二次确认响应")
public class ReauthResult {
    @Schema(description = "reauthTicket")
    private String reauthTicket;
}
