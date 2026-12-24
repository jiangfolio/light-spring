package io.github.jiangbyte.light.system.modular.session.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 踢出会话入参。
 */
@Data
@Schema(description = "踢出会话入参")
public class SessionKickParam {
    /**
     * admin | portal
     */
    @NotBlank(message = "realm 仅支持 admin 或 portal")
    @Schema(description = "admin | portal")
    private String realm;

    @NotNull(message = "user_id 不能为空")
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;

    /**
     * 空则踢该用户全部
     */
    @Schema(description = "空则踢该用户全部")
    private String tokenId;
}
