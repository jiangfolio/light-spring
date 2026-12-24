package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录用户快照。
 */
@Data
@Schema(description = "登录用户快照")
public class LoginUserResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "邮箱")
    private String email;
}
