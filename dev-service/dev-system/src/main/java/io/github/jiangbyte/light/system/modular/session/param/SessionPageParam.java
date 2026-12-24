package io.github.jiangbyte.light.system.modular.session.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话分页查询（realm 缺省报业务错误）。
 */
@Data
@Schema(description = "会话分页查询（realm 缺省报业务错误）")
public class SessionPageParam {
    @Schema(description = "realm")
    private String realm;
    @Schema(description = "用户名")
    private String username;
}
