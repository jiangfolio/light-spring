package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 会话统计响应。
 */
@Data
public class SessionStatsResp {
    private String onlineTotal;
    private String issuedTotal;
    private String issued1h;
    private String adminOnline;
    private String bizOnline;
    private String adminRatioPct;
    private String bizRatioPct;
}
