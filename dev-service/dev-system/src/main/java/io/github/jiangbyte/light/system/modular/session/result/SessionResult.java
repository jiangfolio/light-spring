package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 在线用户聚合行。
 */
@Data
@Schema(description = "在线用户聚合行")
public class SessionResult {
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "location")
    private String location;
    @Schema(description = "loginAt")
    private LocalDateTime loginAt;
    @Schema(description = "tokenCount")
    private String tokenCount;
    @Schema(description = "realm")
    private String realm;
}
