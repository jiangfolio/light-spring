package io.github.jiangbyte.light.portal.modular.profile.param;

import lombok.Data;

/**
 * 个人中心-更新入参。
 */
@Data
public class ProfileUpdateParam {

    /**
     * 昵称（必填）
     */
    private String nickname;
}
