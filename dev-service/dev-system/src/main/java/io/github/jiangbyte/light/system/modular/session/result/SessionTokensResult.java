package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话 Token 列表响应。
 */
@Data
@Schema(description = "会话 Token 列表响应")
public class SessionTokensResult {
    @Schema(description = "列表数据")
    private List<SessionTokenResult> items;
}
