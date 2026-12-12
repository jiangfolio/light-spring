package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 踢出会话入参。
 */
@Data
public class SessionKickReq {
    /**
     * admin | biz
     */
    @NotBlank(message = "realm 仅支持 admin 或 biz")
    private String realm;

    @NotBlank(message = "user_id 不能为空")
    private String userId;

    /**
     * 空则踢该用户全部
     */
    private String tokenId;
}
