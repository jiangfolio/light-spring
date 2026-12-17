package io.github.jiangbyte.light.system.modular.session.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话统计响应。
 */
@Data
public class SessionStatsResult {
    private String onlineTotal;
    private String issuedTotal;
    private String issued1h;
    private String adminOnline;
    private String bizOnline;
    private String adminRatioPct;
    private String bizRatioPct;
}
