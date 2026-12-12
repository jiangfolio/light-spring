package io.github.jiangbyte.light.system.api.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 二次确认响应。
 */
@Data
public class ReauthResp {
    private String reauthTicket;
}
