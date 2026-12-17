package io.github.jiangbyte.light.system.api.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 二次确认响应。
 */
@Data
public class ReauthResult {
    private String reauthTicket;
}
