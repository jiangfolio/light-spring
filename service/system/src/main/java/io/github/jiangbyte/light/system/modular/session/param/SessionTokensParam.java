package io.github.jiangbyte.light.system.modular.session.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话 Token 查询。
 */
@Data
public class SessionTokensParam {
    private String realm;
    private Long user_id;
}
