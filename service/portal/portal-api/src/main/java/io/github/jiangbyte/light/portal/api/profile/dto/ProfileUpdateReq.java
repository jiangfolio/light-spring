package io.github.jiangbyte.light.portal.api.profile.dto;

import lombok.Data;

/**
 * 个人中心-更新入参。
 */
@Data
public class ProfileUpdateReq {

    /**
     * 昵称（必填）
     */
    private String nickname;
}
