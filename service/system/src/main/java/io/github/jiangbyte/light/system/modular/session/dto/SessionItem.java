package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 在线用户聚合行。
 */
@Data
public class SessionItem {
    private String userId;
    private String username;
    private String nickname;
    private String ip;
    private String location;
    private LocalDateTime loginAt;
    private String tokenCount;
    private String realm;
}
