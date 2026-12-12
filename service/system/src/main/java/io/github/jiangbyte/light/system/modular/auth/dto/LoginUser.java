package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录用户快照。
 */
@Data
public class LoginUser {
    private String id;
    private String username;
    private String nickname;
    private String avatar;
    private String orgId;
    private String email;
}
