package io.github.jiangbyte.light.portal.modular.profile.param;

import lombok.Data;

/**
 * 更新头像入参。
 */
@Data
public class ProfileAvatarUpdateParam {

    /**
     * 头像对象存储键（须为已上传完成的对象）
     */
    private String avatar;
}
