package io.github.jiangbyte.light.portal.api.profile;

import io.github.jiangbyte.light.portal.api.profile.dto.MeResp;
import io.github.jiangbyte.light.portal.api.profile.dto.ProfileUpdateReq;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户个人中心 HTTP 契约：当前用户信息与昵称更新。
 */
public interface IProfileManageApi {

    /**
     * 当前用户信息。
     */
    ApiResponse<MeResp> me();

    /**
     * 更新昵称。
     */
    ApiResponse<Void> update(ProfileUpdateReq req);
}
