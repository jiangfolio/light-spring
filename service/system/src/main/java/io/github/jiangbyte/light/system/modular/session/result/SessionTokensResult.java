package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话 Token 列表响应。
 */
@Data
public class SessionTokensResult {
    private List<SessionTokenResult> items;
}
