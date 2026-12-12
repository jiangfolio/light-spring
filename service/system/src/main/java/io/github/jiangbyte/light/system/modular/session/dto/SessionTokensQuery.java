package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话 Token 查询。
 */
@Data
public class SessionTokensQuery {
    private String realm;
    private String user_id;
}
