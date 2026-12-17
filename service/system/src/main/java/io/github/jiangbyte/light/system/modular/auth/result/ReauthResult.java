package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 二次确认响应。
 */
@Data
public class ReauthResult {
    private String reauthTicket;
}
