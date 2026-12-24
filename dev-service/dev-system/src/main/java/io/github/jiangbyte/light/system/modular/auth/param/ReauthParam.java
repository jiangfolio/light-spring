package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 二次确认入参。
 */
@Data
@Schema(description = "二次确认入参")
public class ReauthParam {
    @NotBlank(message = "请输入当前密码")
    @Schema(description = "密码")
    private String password;
}
