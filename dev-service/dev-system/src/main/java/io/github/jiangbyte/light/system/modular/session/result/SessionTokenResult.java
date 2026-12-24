package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话 Token 行。
 */
@Data
@Schema(description = "会话 Token 行")
public class SessionTokenResult {
    /**
     * SHA-256 句柄，用于踢单条
     */
    @Schema(description = "SHA-256 句柄，用于踢单条")
    private String id;

    @Schema(description = "masked")
    private String masked;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "userAgent")
    private String userAgent;
    @Schema(description = "loginAt")
    private LocalDateTime loginAt;
}
