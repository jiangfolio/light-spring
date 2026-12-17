package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 二次确认入参。
 */
@Data
public class ReauthParam {
    @NotBlank(message = "请输入当前密码")
    private String password;
}
