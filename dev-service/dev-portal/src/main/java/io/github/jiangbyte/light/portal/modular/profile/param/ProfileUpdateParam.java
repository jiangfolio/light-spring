package io.github.jiangbyte.light.portal.modular.profile.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 个人中心-更新入参。
 */
@Data
@Schema(description = "个人中心-更新入参")
public class ProfileUpdateParam {

    /**
     * 昵称（必填）
     */
    @Schema(description = "昵称（必填）")
    private String nickname;
}
