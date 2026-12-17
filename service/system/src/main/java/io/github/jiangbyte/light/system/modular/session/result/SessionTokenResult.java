package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话 Token 行。
 */
@Data
public class SessionTokenResult {
    /**
     * SHA-256 句柄，用于踢单条
     */
    private String id;

    private String masked;
    private String ip;
    private String userAgent;
    private LocalDateTime loginAt;
}
