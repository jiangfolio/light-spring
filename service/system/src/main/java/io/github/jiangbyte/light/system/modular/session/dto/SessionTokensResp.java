package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话 Token 列表响应。
 */
@Data
public class SessionTokensResp {
    private List<SessionTokenItem> items;
}
