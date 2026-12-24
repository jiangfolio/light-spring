package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 二次确认入参。
 */
@Data
@Schema(description = "二次确认入参")
public class ReauthParam {

    /**
     * SM2 加密后的密码密文
     */
    @Schema(description = "SM2 加密后的密码密文")
    private String password;
}
