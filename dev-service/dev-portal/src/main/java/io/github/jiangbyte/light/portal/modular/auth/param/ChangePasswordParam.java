package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 修改密码入参。
 */
@Data
@Schema(description = "修改密码入参")
public class ChangePasswordParam {

    /**
     * SM2 加密后的原密码密文
     */
    @Schema(description = "SM2 加密后的原密码密文")
    private String oldPassword;

    /**
     * SM2 加密后的新密码密文
     */
    @Schema(description = "SM2 加密后的新密码密文")
    private String newPassword;
}
