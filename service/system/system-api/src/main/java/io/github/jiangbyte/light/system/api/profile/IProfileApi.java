package io.github.jiangbyte.light.system.api.profile;

import io.github.jiangbyte.light.system.api.profile.dto.ProfileMeResp;
import io.github.jiangbyte.light.system.api.profile.dto.ProfileUpdateReq;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 个人中心 HTTP 契约。
 */
public interface IProfileApi {

    /**
     * 个人中心-当前用户信息。
     */
    ApiResponse<ProfileMeResp> me();

    /**
     * 个人中心-更新（昵称）。
     */
    ApiResponse<Void> update(ProfileUpdateReq req);
}
