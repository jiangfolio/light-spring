package io.github.jiangbyte.light.portal.modular.profile.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 更新头像入参。
 */
@Data
@Schema(description = "更新头像入参")
public class ProfileAvatarUpdateParam {

    /**
     * 头像对象存储键（须为已上传完成的对象）
     */
    @Schema(description = "头像对象存储键（须为已上传完成的对象）")
    private String avatar;
}
