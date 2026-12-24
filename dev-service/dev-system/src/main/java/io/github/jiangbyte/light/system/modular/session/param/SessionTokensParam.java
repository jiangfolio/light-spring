package io.github.jiangbyte.light.system.modular.session.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话 Token 查询。
 */
@Data
@Schema(description = "会话 Token 查询")
public class SessionTokensParam {
    @Schema(description = "realm")
    private String realm;
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
}
