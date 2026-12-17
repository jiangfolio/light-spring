package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录用户快照。
 */
@Data
public class LoginUserResult {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private Long orgId;
    private String email;
}
